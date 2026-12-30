package utils

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.io.File

class PackagingUtilsTest {

    @ParameterizedTest
    @ValueSource(strings = ["javafx-controls-26.0.1-linux.jar", "openjfx-base.jar", "JavaFX-FXML.jar"])
    fun `accepts JavaFX jars`(path: String) {
        assertTrue(isJavafxJar(File(path)))
    }

    @ParameterizedTest
    @ValueSource(strings = ["spring-core.jar", "my-javafx-helper.jar", "/libs/javafx/spring-core.jar"])
    fun `rejects other jars`(path: String) {
        assertFalse(isJavafxJar(File(path)))
    }
}
