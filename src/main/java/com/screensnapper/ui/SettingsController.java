package com.screensnapper.ui;

import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.screensnapper.config.NamingStrategy;
import com.screensnapper.config.Settings;
import com.screensnapper.config.SettingsManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.stage.DirectoryChooser;
import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

public class SettingsController {
    @FXML private TextField dirField;
    @FXML private RadioButton timestampRadio;
    @FXML private RadioButton templateRadio;
    @FXML private ToggleGroup strategyGroup;
    @FXML private TextField patternField;
    @FXML private Label patternHelpLabel;
    @FXML private Label hotkeyLabel;

    private Settings settings;
    private SettingsManager settingsManager;
    private boolean recordingHotkey = false;

    public void init(SettingsManager settingsManager) {
        this.settingsManager = settingsManager;
        this.settings = settingsManager.getSettings();
        
        dirField.setText(settings.getSaveDirectory());
        
        if (settings.getNamingStrategy() == NamingStrategy.TIMESTAMP) {
            timestampRadio.setSelected(true);
            patternField.setText(settings.getNamingConvention());
        } else {
            templateRadio.setSelected(true);
            patternField.setText(settings.getNamingTemplate());
        }
        
        updatePatternHelp();
        updateHotkeyLabel();

        strategyGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == timestampRadio) {
                patternField.setText(settings.getNamingConvention());
            } else {
                patternField.setText(settings.getNamingTemplate());
            }
            updatePatternHelp();
        });
    }

    private void updatePatternHelp() {
        if (timestampRadio.isSelected()) {
            patternHelpLabel.setText("Use yyyy, MM, dd, HH, mm, ss (e.g. Screenshot_yyyyMMdd_HHmmss)");
        } else {
            patternHelpLabel.setText("Use {n} for a sequence number (e.g. Shot_{n})");
        }
    }

    @FXML
    private void handleBrowse() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select Save Directory");
        File defaultDir = new File(settings.getSaveDirectory());
        if (defaultDir.exists()) {
            chooser.setInitialDirectory(defaultDir);
        }
        File selectedDirectory = chooser.showDialog(dirField.getScene().getWindow());
        if (selectedDirectory != null) {
            dirField.setText(selectedDirectory.getAbsolutePath());
        }
    }

    @FXML
    private void handleHotkeyFocus() {
        recordingHotkey = true;
        hotkeyLabel.setText("Recording... Press key(s)");
        hotkeyLabel.setStyle("-fx-border-color: red; -fx-padding: 5;");
        hotkeyLabel.setFocusTraversable(true);
        hotkeyLabel.requestFocus();
    }

    public void setCapturedHotkeys(List<Integer> codes) {
        settings.setHotkeyCodes(codes);
        recordingHotkey = false;
        javafx.application.Platform.runLater(() -> {
            updateHotkeyLabel();
            hotkeyLabel.setStyle("-fx-border-color: grey; -fx-padding: 5;");
        });
    }

    private void updateHotkeyLabel() {
        List<Integer> codes = settings.getHotkeyCodes();
        if (codes == null || codes.isEmpty()) {
            hotkeyLabel.setText("None (Click to set)");
            return;
        }
        String text = codes.stream()
            .map(NativeKeyEvent::getKeyText)
            .collect(Collectors.joining(" + "));
        hotkeyLabel.setText(text);
    }

    @FXML
    private void handleSave() {
        settings.setSaveDirectory(dirField.getText());
        if (timestampRadio.isSelected()) {
            settings.setNamingStrategy(NamingStrategy.TIMESTAMP);
            settings.setNamingConvention(patternField.getText());
        } else {
            settings.setNamingStrategy(NamingStrategy.TEMPLATE);
            settings.setNamingTemplate(patternField.getText());
        }
        settingsManager.saveSettings();
        recordingHotkey = false;
        hotkeyLabel.setStyle("-fx-border-color: grey; -fx-padding: 5;");
    }

    public boolean isRecordingHotkey() {
        return recordingHotkey;
    }
}
