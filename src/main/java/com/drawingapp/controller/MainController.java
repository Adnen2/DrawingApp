package com.drawingapp.controller;

import com.drawingapp.command.*;
import com.drawingapp.factory.ShapeFactory;
import com.drawingapp.logger.*;
import com.drawingapp.model.*;
import com.drawingapp.observer.*;
import com.drawingapp.repository.DrawingRepository;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private Canvas drawingCanvas;
    @FXML private ToggleButton btnRect;
    @FXML private ToggleButton btnCircle;
    @FXML private ToggleButton btnLine;
    @FXML private ColorPicker colorPicker;
    @FXML private TextArea logArea;
    @FXML private ComboBox<String> logStrategyCombo;

    private ToggleGroup shapeToggleGroup;  // créé en Java, pas via FXML
    private GraphicsContext gc;
    private DrawingCanvas canvas;
    private UndoManager undoManager;
    private DrawingEventPublisher publisher;
    private DrawingRepository drawingRepo;

    private double startX, startY;

    @FXML
    public void initialize() {
        gc = drawingCanvas.getGraphicsContext2D();
        canvas = new DrawingCanvas();
        undoManager = new UndoManager();
        publisher = new DrawingEventPublisher();
        drawingRepo = new DrawingRepository();

        // ToggleGroup créé programmatiquement
        shapeToggleGroup = new ToggleGroup();
        btnRect.setToggleGroup(shapeToggleGroup);
        btnCircle.setToggleGroup(shapeToggleGroup);
        btnLine.setToggleGroup(shapeToggleGroup);
        btnRect.setSelected(true);

        // Observers
        publisher.subscribe(AppLogger.getInstance());
        publisher.subscribe(event -> logArea.appendText(event + "\n"));

        colorPicker.setValue(Color.CORNFLOWERBLUE);
        logStrategyCombo.getItems().addAll("Console", "Fichier", "Base de données");
        logStrategyCombo.setValue("Console");

        // Canvas mouse events
        drawingCanvas.setOnMousePressed(e -> {
            startX = e.getX();
            startY = e.getY();
        });

        drawingCanvas.setOnMouseReleased(e -> {
            String shapeType = getSelectedShapeType();
            Color color = colorPicker.getValue();
            ShapeFactory factory = ShapeFactory.getFactory(shapeType);
            IShape shape = factory.createShape(startX, startY, e.getX(), e.getY(), color);
            DrawCommand cmd = new DrawCommand(canvas, shape, gc);
            undoManager.execute(cmd);
            publisher.publish(new DrawingEvent(
                    DrawingEvent.Type.SHAPE_ADDED,
                    shapeType + " @ (" + (int)startX + "," + (int)startY + ")"
            ));
        });

        drawingCanvas.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                IShape found = canvas.findShapeAt(e.getX(), e.getY());
                if (found != null) {
                    DeleteCommand cmd = new DeleteCommand(canvas, found, gc);
                    undoManager.execute(cmd);
                    publisher.publish(new DrawingEvent(
                            DrawingEvent.Type.SHAPE_DELETED, found.getType() + " supprimé"
                    ));
                }
            }
        });
        drawingCanvas.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.getAccelerators().put(
                        new javafx.scene.input.KeyCodeCombination(
                                javafx.scene.input.KeyCode.Y,
                                javafx.scene.input.KeyCombination.CONTROL_DOWN),
                        this::onRedo
                );
                newScene.getAccelerators().put(
                        new javafx.scene.input.KeyCodeCombination(
                                javafx.scene.input.KeyCode.Z,
                                javafx.scene.input.KeyCombination.CONTROL_DOWN),
                        this::onUndo
                );
            }
        });
    }

    @FXML
    public void onUndo() {
        if (undoManager.canUndo()) {
            undoManager.undo();
            publisher.publish(new DrawingEvent(DrawingEvent.Type.UNDO, "Annulation"));
        }
    }

    @FXML
    public void onRedo() {
        if (undoManager.canRedo()) {
            undoManager.redo();
            publisher.publish(new DrawingEvent(DrawingEvent.Type.UNDO, "Rétablissement"));
        }
    }

    @FXML
    public void onClearCanvas() {
        gc.clearRect(0, 0, drawingCanvas.getWidth(), drawingCanvas.getHeight());
        canvas.clear();
        undoManager.clear();
        publisher.publish(new DrawingEvent(DrawingEvent.Type.CANVAS_CLEARED, "Zone effacée"));
    }

    @FXML
    public void onSave() {
        TextInputDialog dialog = new TextInputDialog("Mon dessin");
        dialog.setTitle("Enregistrer");
        dialog.setHeaderText("Nom du dessin");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            try {
                drawingRepo.saveDrawing(name, canvas.getShapes());
                publisher.publish(new DrawingEvent(DrawingEvent.Type.DRAWING_SAVED,
                        "Enregistré : " + name));
                showInfo("Dessin enregistré", "\"" + name + "\" sauvegardé avec succès.");
            } catch (Exception e) {
                showError("Erreur sauvegarde", e.getMessage());
            }
        });
    }

    @FXML
    public void onOpen() {
        try {
            List<String[]> drawings = drawingRepo.listDrawings();
            if (drawings.isEmpty()) {
                showInfo("Aucun dessin", "Aucun dessin enregistré.");
                return;
            }
            ChoiceDialog<String> dialog = new ChoiceDialog<>(
                    drawings.get(0)[1],
                    drawings.stream().map(d -> d[0] + " \u2013 " + d[1]).toList()
            );
            dialog.setTitle("Ouvrir un dessin");
            dialog.setHeaderText("Choisissez un dessin");
            Optional<String> result = dialog.showAndWait();
            result.ifPresent(choice -> {
                int id = Integer.parseInt(choice.split(" \u2013 ")[0]);
                try {
                    List<IShape> loaded = drawingRepo.loadDrawing(id);
                    gc.clearRect(0, 0, drawingCanvas.getWidth(), drawingCanvas.getHeight());
                    canvas.clear();
                    loaded.forEach(s -> { canvas.addShape(s); s.draw(gc); });
                    publisher.publish(new DrawingEvent(DrawingEvent.Type.DRAWING_OPENED,
                            "Ouvert : " + choice));
                } catch (Exception e) {
                    showError("Erreur chargement", e.getMessage());
                }
            });
        } catch (Exception e) {
            showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void onLogStrategyChanged() {
        String selected = logStrategyCombo.getValue();
        ILogStrategy strategy = switch (selected) {
            case "Fichier" -> new FileLogStrategy("drawing_app.log");
            case "Base de données" -> new DatabaseLogStrategy();
            default -> new ConsoleLogStrategy();
        };
        AppLogger.getInstance().setStrategy(strategy);
        AppLogger.getInstance().log("Stratégie de log changée : " + selected);
    }

    private String getSelectedShapeType() {
        Toggle t = shapeToggleGroup.getSelectedToggle();
        if (t == null) return "RECTANGLE";
        return ((ToggleButton) t).getText().toUpperCase();
    }

    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setTitle(title);
        alert.showAndWait();
    }

    private void showError(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setTitle(title);
        alert.showAndWait();
    }
}