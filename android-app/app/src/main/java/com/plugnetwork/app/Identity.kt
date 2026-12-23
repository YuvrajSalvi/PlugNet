package com.plugnetwork.app

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.*
import java.security.spec.ECGenParameterSpec

/** Device key lives in Android Keystore; the private key cannot be exported. */
object Identity {
    private const val ALIAS = "plug_identity"
    private fun store() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private fun ensure(): KeyStore {
        val ks = store()
        if (!ks.containsAlias(ALIAS)) {
            KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, "AndroidKeyStore").apply {
                initialize(
                    KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_SIGN)
                        .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
                        .setDigests(KeyProperties.DIGEST_SHA256).build()
                )
                generateKeyPair()
            }
        }
        return ks
    }

    fun id(): String = ContactCard.userId(ensure().getCertificate(ALIAS).publicKey.encoded)
    fun card(name: String): String {
        val ks = ensure()
        return ContactCard.encode(name, ks.getCertificate(ALIAS).publicKey, ks.getKey(ALIAS, null) as PrivateKey)
    }
    fun delete() = store().deleteEntry(ALIAS)
}
