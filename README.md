# Progress Tracker

A professional JavaFX desktop application for tracking learning roadmaps, tasks, and notes with a modern dark theme.

![Progress Tracker](assets/progress-tracker.png)

## Features

- 📋 **Roadmap Management**: Create and organize learning roadmaps with phases and tasks
- ✅ **Task Tracking**: Add, edit, and track tasks with priorities and categories  
- 📝 **Notes System**: Take and organize notes with markdown support
- 📊 **Progress Dashboard**: Visual progress tracking with charts and statistics
- 🎨 **Modern UI**: Clean, dark theme with Catppuccin color scheme
- 💾 **Data Persistence**: Automatic saving of all your data
- 🚀 **System Integration**: Desktop entry, rofi/dmenu support, application icon

## Screenshots

The application comes with a complete "Web CTF → Professional Pentester" learning roadmap including:
- **Phase 1**: Foundations (HTTP, HTML, JS, Linux, Python, DNS)
- **Phase 2**: Core Web Vulnerabilities (SQL Injection, XSS, CSRF, IDOR, etc.)
- **Phase 3**: Tools & Techniques (Burp Suite, SQLMap, ffuf, etc.)
- **Phase 4**: Advanced Topics (Prototype Pollution, OAuth, SSTI, etc.)
- **Phase 5**: Resources & Platforms (PortSwigger, TryHackMe, HTB, etc.)
- **Phase 6**: CTF Battle Plan (Recon, exploitation, writeup reading)

## Installation

### Prerequisites

```bash
# Arch Linux
sudo pacman -S jdk-openjdk maven

# Optional: for icon generation during build
sudo pacman -S inkscape
```

### Quick Install

```bash
git clone https://github.com/baje555/progress.git
cd progress
./install.sh
```

The installer will:
- Build the application
- Install to `~/.local/share/progress-tracker/`
- Create desktop entry and application icon
- Add launcher script to `~/.local/bin/`
- Make it available in rofi/dmenu

### Usage

After installation, launch Progress Tracker:

- **From rofi/dmenu**: Type `progress-tracker`
- **From terminal**: `progress-tracker`  
- **From application launcher**: Look for "Progress Tracker"

### Uninstall

```bash
./uninstall.sh
```

## Development

### Building

```bash
mvn clean package
```

### Running in Development

```bash
mvn javafx:run
```

### Project Structure

```
src/main/java/com/progresstracker/
├── Main.java                    # Entry point
├── controller/                  # MVC Controllers
│   ├── MainController.java
│   ├── DashboardController.java
│   ├── RoadmapController.java
│   └── NotesController.java
├── model/                       # Data models
│   ├── Roadmap.java
│   ├── Phase.java
│   ├── Task.java
│   ├── Note.java
│   └── AppData.java
├── service/                     # Business logic
│   ├── DataService.java         # JSON persistence
│   └── ProgressService.java     # Progress calculations
└── ui/                          # JavaFX UI components
    ├── MainApp.java
    ├── NotesView.java
    ├── components/              # Reusable components
    └── dialogs/                 # Dialog windows
```

## Data Storage

- **Location**: `~/.local/share/progress-tracker/`
- **Files**: 
  - `data.json` - Your roadmaps and tasks
  - `notes.json` - Your notes  
  - `settings.json` - Application settings
- **Backups**: Automatic backup rotation (`data.json.bak1/2/3`)
- **Format**: JSON with Jackson serialization

## System Requirements

- Java 17 or higher
- Maven 3.6 or higher (for building)
- Linux (tested on Arch Linux)

## Architecture

### MVC Pattern
- **Model**: Data classes (Roadmap, Phase, Task, etc.)
- **View**: FXML files and custom JavaFX components  
- **Controller**: Business logic and event handling

### Services
- **DataService**: Handles JSON serialization, auto-save, and backup rotation
- **ProgressService**: Calculates progress metrics, streaks, and statistics

### Styling
Professional dark theme with Catppuccin colors:
- Primary background: `#1a1a2e`
- Secondary background: `#16213e` 
- Card background: `#0f3460`
- Accent color: `#e94560`
- Success color: `#4caf50`

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is open source and available under the MIT License.

## Support

For issues or questions:
- Open an issue on GitHub
- Check the JavaFX documentation: https://openjfx.io/
- Jackson JSON documentation: https://github.com/FasterXML/jackson