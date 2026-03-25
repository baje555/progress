#!/bin/bash
# ─────────────────────────────────────────────────────────────
# Progress Tracker — Arch Linux installer
# Run once from the project directory:  bash install.sh
# ─────────────────────────────────────────────────────────────
set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
JAR="$PROJECT_DIR/target/progress-tracker-1.0.0.jar"
ICON_SRC="$PROJECT_DIR/assets/progress-tracker.png"

echo "🚀 Installing Progress Tracker for Arch Linux..."
echo "Project directory: $PROJECT_DIR"

# ── 0. Check dependencies ─────────────────────────────────────
echo "Checking dependencies..."
if ! command -v java >/dev/null 2>&1; then
    echo "❌ Java not found. Install with: sudo pacman -S jdk-openjdk"
    exit 1
fi

if ! command -v mvn >/dev/null 2>&1; then
    echo "❌ Maven not found. Install with: sudo pacman -S maven"
    exit 1
fi

# ── 1. Create icon if needed ──────────────────────────────────
if [ ! -f "$ICON_SRC" ]; then
    echo "Creating application icon..."
    if [ -f "create-icon.sh" ]; then
        ./create-icon.sh
    else
        echo "⚠️  Icon creation script not found, using default icon"
    fi
fi

# ── 2. Build fat jar if not present ──────────────────────────
if [ ! -f "$JAR" ]; then
    echo "Building application..."
    cd "$PROJECT_DIR" && mvn clean package -q
    echo "✓ Build completed"
fi

# ── 3. Install icon ───────────────────────────────────────────
ICON_DIR="$HOME/.local/share/icons/hicolor/256x256/apps"
mkdir -p "$ICON_DIR"

if [ -f "$ICON_SRC" ]; then
    cp "$ICON_SRC" "$ICON_DIR/progress-tracker.png"
    echo "✓ Icon installed → $ICON_DIR/progress-tracker.png"
else
    echo "⚠️  Icon not found, application will use default icon"
fi

# ── 4. Install application ────────────────────────────────────
APP_DIR="$HOME/.local/share/progress-tracker"
mkdir -p "$APP_DIR"
cp "$JAR" "$APP_DIR/progress-tracker.jar"
echo "✓ Application installed → $APP_DIR/progress-tracker.jar"

# ── 5. Install launcher script ────────────────────────────────
BIN_DIR="$HOME/.local/bin"
mkdir -p "$BIN_DIR"
cat > "$BIN_DIR/progress-tracker" << EOF
#!/bin/bash
# Progress Tracker launcher
cd "\$HOME"
exec java -jar "$APP_DIR/progress-tracker.jar" "\$@"
EOF
chmod +x "$BIN_DIR/progress-tracker"
echo "✓ Launcher installed → $BIN_DIR/progress-tracker"

# ── 6. Install .desktop entry ─────────────────────────────────
DESKTOP_DIR="$HOME/.local/share/applications"
mkdir -p "$DESKTOP_DIR"
cat > "$DESKTOP_DIR/progress-tracker.desktop" << EOF
[Desktop Entry]
Version=1.0
Type=Application
Name=Progress Tracker
GenericName=Learning Progress Tracker
Comment=Track your learning roadmaps, tasks, and notes
Exec=$BIN_DIR/progress-tracker
Icon=progress-tracker
Terminal=false
Categories=Education;Utility;Development;
Keywords=progress;tracker;notes;roadmap;learning;tasks;productivity;
StartupWMClass=Progress Tracker
MimeType=application/json;
EOF
echo "✓ Desktop entry installed → $DESKTOP_DIR/progress-tracker.desktop"

# ── 7. Update desktop database ────────────────────────────────
if command -v update-desktop-database >/dev/null 2>&1; then
    update-desktop-database "$DESKTOP_DIR" 2>/dev/null || true
fi

if command -v gtk-update-icon-cache >/dev/null 2>&1; then
    gtk-update-icon-cache -f -t "$HOME/.local/share/icons/hicolor" 2>/dev/null || true
fi

# ── 8. Ensure ~/.local/bin is in PATH ────────────────────────
if ! echo "$PATH" | grep -q "$HOME/.local/bin"; then
    echo ""
    echo "⚠️  Add this to your ~/.bashrc or ~/.zshrc:"
    echo "   export PATH=\"\$HOME/.local/bin:\$PATH\""
    echo "   Then restart your terminal or run: source ~/.bashrc"
fi

echo ""
echo "🎉 Installation completed successfully!"
echo ""
echo "You can now launch Progress Tracker:"
echo "  • From rofi/dmenu: type 'progress-tracker' or 'Progress Tracker'"
echo "  • From terminal: progress-tracker"
echo "  • From your application launcher (appears as 'Progress Tracker')"
echo "  • Data will be stored in: $HOME/.local/share/progress-tracker/"
echo ""
echo "To uninstall, run: rm -rf $APP_DIR $BIN_DIR/progress-tracker $DESKTOP_DIR/progress-tracker.desktop $ICON_DIR/progress-tracker.png"
