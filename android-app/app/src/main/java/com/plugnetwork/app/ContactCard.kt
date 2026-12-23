package com.plugnetwork.app

import java.security.*
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

data class Card(val id: String, val name: String, val publicKey: String)

/** Signed QR payload: PLUG1|publicKey|name|signature. Pure JVM, so it is unit-testable. */
object ContactCard {
    private fun enc(b: ByteArray) = Base64.getUrlEncoder().withoutPadding().encodeToString(b)
    private fun dec(s: String) = Base64.getUrlDecoder().decode(s)

    fun userId(publicKey: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(publicKey).take(16)
            .joinToString("") { "%02x".format(it) }

    fun encode(name: String, publicKey: PublicKey, privateKey: PrivateKey): String {
        val body = "PLUG1|${enc(publicKey.encoded)}|${enc(name.toByteArray())}"
        val sig = Signature.getInstance("SHA256withECDSA").run {
            initSign(privateKey); update(body.toByteArray()); sign()
        }
        return "$body|${enc(sig)}"
    }

    fun decode(text: String): Card? = runCatching {
        val p = text.split("|")
        require(p.size == 4 && p[0] == "PLUG1" && text.length < 1000)
        val key = dec(p[1])
        val public = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(key))
        val ok = Signature.getInstance("SHA256withECDSA").run {
            initVerify(public); update(text.substringBeforeLast("|").toByteArray()); verify(dec(p[3]))
        }
        require(ok)
        val name = String(dec(p[2])).trim().take(40)
        require(name.isNotEmpty())
        Card(userId(key), name, p[1])
    }.getOrNull()
}
