package bylaev.nonce.core

import kotlin.test.Test
import kotlin.test.assertEquals

class CoreVersionTest {
    @Test
    fun versionIsDefined() {
        assertEquals("0.1.0", CoreVersion.VERSION)
    }
}
