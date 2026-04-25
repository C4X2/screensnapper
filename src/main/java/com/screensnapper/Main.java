package com.screensnapper;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;
import com.screensnapper.config.SettingsManager;
import com.screensnapper.core.ScreenshotEngine;
import com.screensnapper.ui.SettingsController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.*;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main extends Application {
    private SettingsManager settingsManager;
    private ScreenshotEngine screenshotEngine;
    private SettingsController controller;
    
    // Track currently pressed keys
    private final Set<Integer> currentlyPressedKeys = new CopyOnWriteArraySet<>();
    // Track keys captured during recording
    private final Set<Integer> recordedKeys = new TreeSet<>();

    @Override
    public void start(Stage primaryStage) throws Exception {
        settingsManager = new SettingsManager();
        screenshotEngine = new ScreenshotEngine(settingsManager.getSettings());

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/screensnapper/ui/settings.fxml"));
        Parent root = loader.load();
        controller = loader.getController();
        controller.init(settingsManager);

        setupJNativeHook();

        primaryStage.setTitle("ScreenSnapper Settings");
        primaryStage.setScene(new Scene(root));
        primaryStage.setOnCloseRequest(e -> shutdown());
        primaryStage.show();
    }

    private void setupJNativeHook() {
        Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
        logger.setLevel(Level.OFF);
        logger.setUseParentHandlers(false);

        try {
            GlobalScreen.registerNativeHook();
        } catch (NativeHookException ex) {
            System.err.println("Problem registering native hook: " + ex.getMessage());
            return;
        }

        GlobalScreen.addNativeKeyListener(new NativeKeyListener() {
            @Override
            public void nativeKeyPressed(NativeKeyEvent e) {
                int keyCode = e.getKeyCode();
                currentlyPressedKeys.add(keyCode);

                if (controller != null && controller.isRecordingHotkey()) {
                    recordedKeys.add(keyCode);
                } else {
                    checkHotkeyMatch();
                }
            }

            @Override
            public void nativeKeyReleased(NativeKeyEvent e) {
                int keyCode = e.getKeyCode();
                currentlyPressedKeys.remove(keyCode);

                if (controller != null && controller.isRecordingHotkey()) {
                    // If we were recording and all keys are released, finalize the recording
                    if (currentlyPressedKeys.isEmpty() && !recordedKeys.isEmpty()) {
                        List<Integer> finalKeys = new ArrayList<>(recordedKeys);
                        controller.setCapturedHotkeys(finalKeys);
                        recordedKeys.clear();
                    }
                }
            }
        });
    }

    private void checkHotkeyMatch() {
        List<Integer> targetHotkey = settingsManager.getSettings().getHotkeyCodes();
        if (targetHotkey == null || targetHotkey.isEmpty()) return;

        // Check if currentlyPressedKeys contains ALL keys in targetHotkey 
        // AND no extra keys are pressed (for a clean trigger)
        if (currentlyPressedKeys.size() == targetHotkey.size() && 
            currentlyPressedKeys.containsAll(targetHotkey)) {
            screenshotEngine.takeScreenshot();
        }
    }

    private void shutdown() {
        try {
            GlobalScreen.unregisterNativeHook();
        } catch (NativeHookException e) {
            e.printStackTrace();
        }
        Platform.exit();
        System.exit(0);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
