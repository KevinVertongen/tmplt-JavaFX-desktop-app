package be.mnt.template.application;

import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * JavaFX can only be launched once per JVM: a second launching test needs its own fork.
 */
class ApplicationStartupTest {

    @AfterEach
    void exitJavaFX() {
        Platform.exit();
    }

    @Test
    @Timeout(60)
    void startsAndShowsTemplateWindow() {
        // Application.launch blocks until the app exits, so it needs its own thread
        final CompletableFuture<Void> application = CompletableFuture.runAsync(
                () -> SpringApplication.main(new String[]{
                        "--spring.profiles.active=test",
                        "--spring.datasource.url=jdbc:h2:mem:startup-test"}),
                task -> Thread.ofPlatform().daemon().name("javafx-launcher").start(task));

        await().atMost(Duration.ofSeconds(30))
                .ignoreException(IllegalStateException.class) // toolkit not initialized yet
                .untilAsserted(() -> {
                    if (application.isDone()) {
                        application.join(); // surfaces the startup failure instead of a timeout
                    }
                    assertThat(showingStageTitles()).containsExactly("Template");
                });

        Platform.exit();
        assertThat(application).succeedsWithin(Duration.ofSeconds(10));
    }

    private static List<String> showingStageTitles() {
        return CompletableFuture.supplyAsync(() -> Window.getWindows().stream()
                        .filter(Window::isShowing)
                        .map(Stage.class::cast)
                        .map(Stage::getTitle)
                        .toList(), Platform::runLater)
                .orTimeout(5, TimeUnit.SECONDS)
                .join();
    }
}
