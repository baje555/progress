#!/bin/bash
# ─────────────────────────────────────────────────────────────
# Progress Tracker — Uninstaller for Arch Linux
# ─────────────────────────────────────────────────────────────
set -e

echo "🗑️  Uninstalling Progress Tracker..."

# Define paths
APP_DIR="$HOME/.local/share/progress-tracker"
BIN_FILE="$HOME/.local/bin/progress-tracker"
DESKTOP_FILE="$HOME/.local/share/applications/progress-tracker.desktop"
ICON_FILE="$HOME/.local/share/icons/hicolor/256x256/apps/progress-tracker.png"

# Remove files
if [ -d "$APP_DIR" ]; then
    rm -rf "$APP_DIR"
    echo "✓ Removed application directory"
fi

if [ -f "$BIN_FILE" ]; then
    rm "$BIN_FILE"
    echo "✓ Removed launcher script"
fi

if [ -f "$DESKTOP_FILE" ]; then
    rm "$DESKTOP_FILE"
    echo "✓ Removed desktop entry"
fi

if [ -f "$ICON_FILE" ]; then
    rm "$ICON_FILE"
    echo "✓ Removed application icon"
fi

# Update desktop database
if command -v update-desktop-database >/dev/null 2>&1; then
    update-desktop-database "$HOME/.local/share/applications" 2>/dev/null || true
fi

if command -v gtk-update-icon-cache >/dev/null 2>&1; then
    gtk-update-icon-cache -f -t "$HOME/.local/share/icons/hicolor" 2>/dev/null || true
fi

echo ""
echo "🎉 Progress Tracker has been completely uninstalled!"
echo ""
echo "Note: Your data files may still exist in ~/.local/share/progress-tracker/"
echo "If you want to remove them as well, run:"
echo "  rm -rf ~/.local/share/progress-tracker/"