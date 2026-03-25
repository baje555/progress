# Changelog

All notable changes to Progress Tracker will be documented in this file.

## [1.0.0] - 2026-03-25

### Added
- Initial release of Progress Tracker
- Complete roadmap management system with phases and tasks
- Notes system with markdown support
- Progress dashboard with visual tracking
- Modern dark theme with Catppuccin color scheme
- Automatic data persistence with JSON storage
- System integration for Arch Linux (desktop entry, rofi support)
- Default "Web CTF → Professional Pentester" learning roadmap
- Task management with priorities and categories
- Backup rotation system for data safety
- Auto-save functionality

### Features
- **Roadmap Management**: Create, edit, and organize learning roadmaps
- **Phase Tracking**: Break down roadmaps into phases with progress tracking
- **Task Management**: Add tasks with priorities, categories, due dates, and notes
- **Progress Visualization**: Dashboard with charts and progress metrics
- **Notes System**: Take and organize notes with markdown rendering
- **Data Persistence**: Auto-save to JSON with backup rotation
- **System Integration**: Desktop entry, application icon, rofi/dmenu support

### Technical Details
- Built with Java 17 and JavaFX 21
- Maven build system
- Jackson for JSON serialization
- MVC architecture pattern
- Automatic installation and uninstallation scripts
- Linux-standard data directory (`~/.local/share/progress-tracker/`)

### Installation
- One-command installation: `./install.sh`
- Clean uninstallation: `./uninstall.sh`
- Rofi/dmenu integration
- Application launcher integration