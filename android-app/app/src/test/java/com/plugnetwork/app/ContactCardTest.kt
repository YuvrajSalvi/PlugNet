package com.plugnetwork.app

import java.security.KeyPairGenerator
import java.security.spec.ECGenParameterSpec
import org.junit.Assert.*
import org.junit.Test

class ContactCardTest {
    private fun keys() = KeyPairGenerator.getInstance("EC").run {
        initialize(ECGenParameterSpec("secp256r1")); generateKeyPair()
    }
    @Test fun roundTrip() {
        val k = keys()
        val card = ContactCard.decode(ContactCard.encode("युवराज | A", k.public, k.private))!!
        assertEquals("युवराज | A", card.name)
        assertEquals(ContactCard.userId(k.public.encoded), card.id)
        assertEquals(32, card.id.length)
    }
    @Test fun rejectsChangedName() {
        val k = keys()
        val p = ContactCard.encode("Asha", k.public, k.private).split("|").toMutableList()
        p[2] = "UmF2aQ"
        assertNull(ContactCard.decode(p.joinToString("|")))
    }
    @Test fun rejectsAnotherKey() {
        val a = keys(); val b = keys()
        assertNull(ContactCard.decode(ContactCard.encode("Asha", a.public, b.private)))
    }
    @Test fun rejectsJunk() {
        assertNull(ContactCard.decode("hello"))
        assertNull(ContactCard.decode("PLUG1|x|y|z"))
    }
}
