# ScreenSnapper

A JavaFX desktop application for capturing screenshots using global hotkeys.

## Features
- **Global Hotkeys:** Works even when the application is minimized.
- **Configurable Save Location:** Choose where your screenshots are saved.
- **Customizable Naming:** Use Java `DateTimeFormatter` patterns to name your files.
- **Easy Hotkey Setup:** Click the hotkey area and press any key combination to set it.

## Prerequisites
- **Java 21** or higher.
- **Gradle** (or use the provided build configuration with your IDE).

## How to Run
1.  Clone the project or copy the files.
2.  Open a terminal in the project root.
3.  Run the application using Gradle:
    ```bash
    gradle run
    ```
4.  The settings window will appear.
5.  Configure your desired save directory, naming pattern, and hotkey.
6.  Click **Save & Apply**.
7.  Press your hotkey at any time to take a full-screen screenshot!

## Configuration
Settings are stored in `~/.screensnapper/config.json`.
