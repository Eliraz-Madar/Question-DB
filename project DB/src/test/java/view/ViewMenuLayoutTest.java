package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.Duration;

class ViewMenuLayoutTest {
	@BeforeAll
	static void startJavaFx() {
		Platform.startup(() -> Platform.setImplicitExit(false));
	}

	@AfterAll
	static void stopJavaFx() {
		Platform.exit();
	}

	@Test
	void longFormsAndNavigationRemainReachable() throws Exception {
		assumeTrue("jdbc:invalid:test".equals(System.getenv("DB_URL")) && Files.isRegularFile(Path.of(".env")),
				"Set DB_URL=jdbc:invalid:test and provide an .env file to run without connecting to a database");
		CompletableFuture<Void> result = new CompletableFuture<>();
		Platform.runLater(() -> {
			Stage stage = new Stage();
			try {
				stage.setX(-10000);
				stage.setY(-10000);
				new ViewMenu(stage);
				stage.setWidth(820);
				stage.setHeight(580);
				Parent root = stage.getScene().getRoot();
				layout(root);
				ScrollPane scroll = (ScrollPane) root.lookup(".content-scroll");
				assertNotNull(scroll);
				ScrollPane navigationScroll = (ScrollPane) root.lookup(".sidebar-scroll");
				assertNotNull(navigationScroll);
				assertControlsWithinScrollExtent(navigationScroll);
				assertReachableAtBottom(root, navigationScroll, findNavigation(root, "Save and exit"));

				navigate(root, "Create manual exam");
				chooseTenAnswers(root);
				List<TextField> answers = visibleTextFields(root).stream()
						.filter(field -> "Enter answer here".equals(field.getText()))
						.collect(Collectors.toList());
				assertEquals(10, answers.size());
				assertTrue(visibleTextFields(root).stream()
						.anyMatch(field -> "Please enter your ID".equals(field.getText())));
				assertControlsWithinScrollExtent(scroll);
				assertReachableAtBottom(root, scroll, answers.get(9));

				navigate(root, "Add question");
				chooseTenAnswers(root);
				List<TextField> questionFields = visibleTextFields(root);
				assertEquals(12, questionFields.size());
				assertControlsWithinScrollExtent(scroll);
				assertReachableAtBottom(root, scroll, questionFields.get(questionFields.size() - 1));
				chooseQuestionType(root, "Open Question");
				assertEquals(3, visibleTextFields(root).size());
				assertControlsWithinScrollExtent(scroll);

				String[] navigation = { "Browse questions", "Edit question", "Delete question", "Edit answer", "Delete answer",
						"Create auto exam", "Clone an exam", "View saved exams", "Add question to exam",
						"Create manual exam" };
				for (String name : navigation) {
					navigate(root, name);
					assertEquals(scroll.getVmin(), scroll.getVvalue());
					assertControlsWithinScrollExtent(scroll);
				}
				assertEquals(3, visibleTextFields(root).size());
				result.complete(null);
			} catch (Throwable failure) {
				result.completeExceptionally(failure);
			} finally {
				stage.close();
			}
		});
		result.get(30, TimeUnit.SECONDS);
	}

	private static void navigate(Parent root, String text) {
		findNavigation(root, text).fire();
		layout(root);
	}

	private static Button findNavigation(Parent root, String text) {
		return root.lookupAll(".nav-button").stream()
				.map(Button.class::cast)
				.filter(node -> text.equals(node.getText()))
				.findFirst().orElseThrow();
	}

	private static void chooseTenAnswers(Parent root) {
		chooseQuestionType(root, "American Question");
		ComboBox<?> count = root.lookupAll(".combo-box").stream()
				.map(ComboBox.class::cast)
				.filter(node -> isDisplayed(node) && node.getItems().contains(10))
				.findFirst().orElseThrow();
		count.getSelectionModel().select(9);
		layout(root);
	}

	private static void chooseQuestionType(Parent root, String text) {
		RadioButton radio = root.lookupAll(".radio-button").stream()
				.map(RadioButton.class::cast)
				.filter(node -> isDisplayed(node) && text.equals(node.getText()))
				.findFirst().orElseThrow();
		radio.fire();
		layout(root);
	}

	private static List<TextField> visibleTextFields(Parent root) {
		return root.lookupAll(".text-field").stream()
				.filter(TextField.class::isInstance)
				.map(TextField.class::cast)
				.filter(ViewMenuLayoutTest::isDisplayed)
				.sorted(Comparator.comparingDouble(field -> field.localToScene(field.getBoundsInLocal()).getMinY()))
				.collect(Collectors.toList());
	}

	private static boolean isDisplayed(Node node) {
		for (Node current = node; current != null; current = current.getParent()) {
			if (!current.isVisible()) {
				return false;
			}
		}
		return true;
	}

	private static void assertControlsWithinScrollExtent(ScrollPane scroll) {
		Node content = scroll.getContent();
		Bounds extent = content.getLayoutBounds();
		Set<Node> controls = new LinkedHashSet<>();
		for (String selector : new String[] { ".button", ".text-field", ".combo-box", ".radio-button", ".label" }) {
			controls.addAll(content.lookupAll(selector));
		}
		for (Node control : controls) {
			if (!isDisplayed(control)) {
				continue;
			}
			Bounds bounds = content.sceneToLocal(control.localToScene(control.getLayoutBounds()));
			assertTrue(bounds.getMinX() >= extent.getMinX() - 1 && bounds.getMaxX() <= extent.getMaxX() + 1
					&& bounds.getMinY() >= extent.getMinY() - 1 && bounds.getMaxY() <= extent.getMaxY() + 1,
					"Control outside scrollable content: " + control + " " + bounds + " / " + extent);
		}
	}

	private static void assertReachableAtBottom(Parent root, ScrollPane scroll, Node target) {
		assertTrue(scroll.getContent().getLayoutBounds().getHeight() > scroll.getViewportBounds().getHeight(),
				"Long form should overflow its scroll viewport");
		scroll.setVvalue(scroll.getVmax());
		layout(root);
		Node viewport = scroll.lookup(".viewport");
		Bounds viewportBounds = viewport.localToScene(viewport.getBoundsInLocal());
		Bounds targetBounds = target.localToScene(target.getBoundsInLocal());
		assertTrue(targetBounds.getMinY() >= viewportBounds.getMinY() - 1,
				"Target above viewport: " + targetBounds + " / " + viewportBounds);
		assertTrue(targetBounds.getMaxY() <= viewportBounds.getMaxY() + 1,
				"Target below viewport: " + targetBounds + " / " + viewportBounds
						+ "; content: " + scroll.getContent().localToScene(scroll.getContent().getBoundsInLocal())
						+ "; parent: " + target.getParent().localToScene(target.getParent().getBoundsInLocal())
						+ "; scroll: " + scroll.getVvalue());
	}

	private static void layout(Parent root) {
		root.applyCss();
		root.layout();
		Object pulse = new Object();
		PauseTransition wait = new PauseTransition(Duration.millis(50));
		wait.setOnFinished(event -> Platform.exitNestedEventLoop(pulse, null));
		wait.play();
		Platform.enterNestedEventLoop(pulse);
	}
}
