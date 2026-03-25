package com.progresstracker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.progresstracker.model.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class DataService {
    private static final String DATA_DIR = System.getProperty("user.home") + "/.local/share/progress-tracker";
    private static final String DATA_FILE = DATA_DIR + "/data.json";
    private static final String SETTINGS_FILE = DATA_DIR + "/settings.json";
    private static final int BACKUP_COUNT = 3;

    private final ObjectMapper objectMapper;
    private AppData appData;
    private ScheduledExecutorService autoSaveExecutor;
    private Runnable onDataChanged;

    public DataService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.autoSaveExecutor = Executors.newScheduledThreadPool(1, r -> {
            Thread t = new Thread(r, "AutoSaveThread");
            t.setDaemon(true);
            return t;
        });
        initializeDataDirectory();
    }

    private void initializeDataDirectory() {
        try {
            Path dataPath = Paths.get(DATA_DIR);
            if (!Files.exists(dataPath)) {
                Files.createDirectories(dataPath);
            }
        } catch (IOException e) {
            System.err.println("Failed to create data directory: " + e.getMessage());
        }
    }

    public void loadData() {
        File dataFile = new File(DATA_FILE);
        if (dataFile.exists()) {
            try {
                this.appData = objectMapper.readValue(dataFile, AppData.class);
                // If no roadmaps exist, load default
                if (this.appData.getRoadmaps().isEmpty()) {
                    loadDefaultRoadmap();
                    saveData();
                }
            } catch (IOException e) {
                System.err.println("Failed to load data: " + e.getMessage());
                this.appData = new AppData();
                loadDefaultRoadmap();
                attemptRestoreFromBackup();
            }
        } else {
            this.appData = new AppData();
            loadDefaultRoadmap();
            saveData();
        }
    }

    public com.progresstracker.model.NotesData loadNotesData() {
        File notesFile = new File(DATA_DIR + "/notes.json");
        try {
            if (notesFile.exists()) {
                return objectMapper.readValue(notesFile, com.progresstracker.model.NotesData.class);
            }
        } catch (IOException e) {
            System.err.println("Failed to load notes: " + e.getMessage());
        }
        return new com.progresstracker.model.NotesData();
    }

    public void saveNotesData(com.progresstracker.model.NotesData notesData) {
        try {
            File notesFile = new File(DATA_DIR + "/notes.json");
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(notesFile, notesData);
        } catch (IOException e) {
            System.err.println("Failed to save notes: " + e.getMessage());
        }
    }

    private void loadDefaultRoadmap() {
        Roadmap roadmap = new Roadmap("Web CTF → Professional Pentester");
        roadmap.setIconEmoji("🔐");
        roadmap.setCategory("Learning");
        roadmap.setDescription("Complete journey from zero to professional web pentester via CTF competitions");

        // Phase 1: Foundations
        Phase phase1 = new Phase("Foundations");
        phase1.setColorHex("#3B8BD4");
        phase1.setTimeEstimate("Months 1–2");
        phase1.setOrderIndex(0);
        phase1.getTips().add("Don't skip HTTP internals — 80% of web vulns are about manipulating HTTP. Read every request/response in Burp Suite before you touch any tool.");
        
        phase1.addTask(createTask("HTTP / HTTPS", "Methods, headers, status codes, cookies, request/response lifecycle", TaskPriority.HIGH, TaskCategory.SKILL));
        phase1.addTask(createTask("HTML + JS Basics", "DOM structure, forms, JavaScript execution model, browser rendering", TaskPriority.HIGH, TaskCategory.SKILL));
        phase1.addTask(createTask("Browser DevTools", "Network tab, console, sources panel, inspecting cookies and storage", TaskPriority.HIGH, TaskCategory.SKILL));
        phase1.addTask(createTask("Linux CLI", "Bash commands, curl, grep, file system navigation, permissions", TaskPriority.CRITICAL, TaskCategory.SKILL));
        phase1.addTask(createTask("Python Scripting", "Requests library, BeautifulSoup, writing exploit automation scripts", TaskPriority.HIGH, TaskCategory.SKILL));
        phase1.addTask(createTask("DNS & Networking", "IP addressing, ports, DNS resolution, TCP/IP basics", TaskPriority.MEDIUM, TaskCategory.SKILL));
        roadmap.addPhase(phase1);

        // Phase 2: Core Web Vulnerabilities
        Phase phase2 = new Phase("Core Web Vulnerabilities");
        phase2.setColorHex("#1D9E75");
        phase2.setTimeEstimate("Months 2–4");
        phase2.setOrderIndex(1);
        phase2.getTips().add("Learn each vuln by: (1) understand concept, (2) exploit a known lab, (3) read a writeup, (4) solve a CTF challenge.");
        
        phase2.addTask(createTask("SQL Injection", "UNION-based, blind, time-based, error-based, filter bypass", TaskPriority.CRITICAL, TaskCategory.SKILL));
        phase2.addTask(createTask("XSS", "Reflected, stored, DOM-based XSS, CSP bypass, payload crafting", TaskPriority.CRITICAL, TaskCategory.SKILL));
        phase2.addTask(createTask("CSRF", "Token bypass, SameSite cookie abuse, state-changing request exploitation", TaskPriority.HIGH, TaskCategory.SKILL));
        phase2.addTask(createTask("IDOR", "Object reference manipulation, horizontal/vertical privilege escalation", TaskPriority.HIGH, TaskCategory.SKILL));
        phase2.addTask(createTask("Path Traversal / LFI", "Directory escape sequences, local/remote file inclusion chains", TaskPriority.HIGH, TaskCategory.SKILL));
        phase2.addTask(createTask("SSRF", "Internal port scanning, cloud metadata exploitation (AWS/GCP/Azure)", TaskPriority.HIGH, TaskCategory.SKILL));
        phase2.addTask(createTask("XXE", "XML external entity injection, file read, SSRF via XXE", TaskPriority.MEDIUM, TaskCategory.SKILL));
        phase2.addTask(createTask("Broken Authentication", "JWT attacks (alg:none, weak secret), session fixation, brute force", TaskPriority.HIGH, TaskCategory.SKILL));
        phase2.addTask(createTask("Command Injection", "OS command injection, semicolon/pipe/backtick bypass, RCE chains", TaskPriority.CRITICAL, TaskCategory.SKILL));
        phase2.addTask(createTask("Insecure Deserialization", "PHP, Python, Java object deserialization gadget chains", TaskPriority.MEDIUM, TaskCategory.SKILL));
        roadmap.addPhase(phase2);

        // Phase 3: Tools & Techniques
        Phase phase3 = new Phase("Tools & Techniques");
        phase3.setColorHex("#BA7517");
        phase3.setTimeEstimate("Months 3–5");
        phase3.setOrderIndex(2);
        phase3.getTips().add("Burp Suite is your most important tool. Spend at least 2 weeks mastering it before relying on automated scanners.");
        
        phase3.addTask(createTask("Burp Suite", "Proxy, Intruder (cluster bomb/sniper), Repeater, Decoder, Scanner", TaskPriority.CRITICAL, TaskCategory.TOOL));
        phase3.addTask(createTask("SQLMap", "Automated SQL injection, tamper scripts, OS shell, cookie injection", TaskPriority.HIGH, TaskCategory.TOOL));
        phase3.addTask(createTask("ffuf / gobuster", "Directory fuzzing, parameter fuzzing, vhost discovery, custom wordlists", TaskPriority.HIGH, TaskCategory.TOOL));
        phase3.addTask(createTask("Nikto / Wfuzz", "Web server misconfiguration scanning and fuzzing", TaskPriority.MEDIUM, TaskCategory.TOOL));
        phase3.addTask(createTask("JWT_tool", "JWT forgery, algorithm confusion, secret cracking, playbook mode", TaskPriority.HIGH, TaskCategory.TOOL));
        phase3.addTask(createTask("curl + Python Requests", "Manual exploitation scripting, custom headers, cookie manipulation", TaskPriority.HIGH, TaskCategory.TOOL));
        roadmap.addPhase(phase3);

        // Phase 4: Advanced Topics
        Phase phase4 = new Phase("Advanced Topics");
        phase4.setColorHex("#993556");
        phase4.setTimeEstimate("Months 5–9");
        phase4.setOrderIndex(3);
        phase4.getTips().add("At this stage, combine multiple vulnerabilities to form exploit chains. Real bugs are rarely single-step.");
        
        phase4.addTask(createTask("Prototype Pollution", "JavaScript __proto__ chain abuse, server-side and client-side exploitation", TaskPriority.HIGH, TaskCategory.SKILL));
        phase4.addTask(createTask("OAuth 2.0 Attacks", "Authorization code interception, open redirect abuse, token leakage", TaskPriority.HIGH, TaskCategory.SKILL));
        phase4.addTask(createTask("SSTI", "Server-side template injection in Jinja2, Twig, Smarty, Freemarker", TaskPriority.HIGH, TaskCategory.SKILL));
        phase4.addTask(createTask("HTTP Request Smuggling", "CL.TE, TE.CL, TE.TE desync attacks, backend bypass", TaskPriority.CRITICAL, TaskCategory.SKILL));
        phase4.addTask(createTask("Cache Poisoning", "Web cache deception, unkeyed header injection, cache key manipulation", TaskPriority.HIGH, TaskCategory.SKILL));
        phase4.addTask(createTask("GraphQL Attacks", "Introspection abuse, injection, IDOR via GraphQL, batching attacks", TaskPriority.HIGH, TaskCategory.SKILL));
        phase4.addTask(createTask("WAF Bypass", "Encoding tricks, chunked transfer, header injection, filter evasion", TaskPriority.HIGH, TaskCategory.SKILL));
        phase4.addTask(createTask("Source Code Review", "White-box analysis, dangerous function patterns, taint analysis", TaskPriority.MEDIUM, TaskCategory.SKILL));
        roadmap.addPhase(phase4);

        // Phase 5: Resources & Platforms
        Phase phase5 = new Phase("Resources & Platforms");
        phase5.setColorHex("#534AB7");
        phase5.setTimeEstimate("Use throughout");
        phase5.setOrderIndex(4);
        phase5.getTips().add("After every CTF — whether you solve it or not — read ALL public writeups. This is the fastest learning method.");
        
        phase5.addTask(createTask("PortSwigger Web Academy", "Best free web vuln labs. Start here. Every topic has guided labs. portswigger.net/web-security", TaskPriority.CRITICAL, TaskCategory.RESOURCE));
        phase5.addTask(createTask("TryHackMe", "Beginner-friendly guided rooms. Great for Phases 1-2. tryhackme.com", TaskPriority.HIGH, TaskCategory.RESOURCE));
        phase5.addTask(createTask("Hack The Box", "Harder, more realistic machines. Aim for this after TryHackMe. hackthebox.com", TaskPriority.HIGH, TaskCategory.RESOURCE));
        phase5.addTask(createTask("PentesterLab", "Excellent web-specific labs with source code review exercises.", TaskPriority.HIGH, TaskCategory.RESOURCE));
        phase5.addTask(createTask("CTFtime.org", "Calendar of all upcoming CTF competitions worldwide. ctftime.org", TaskPriority.HIGH, TaskCategory.RESOURCE));
        phase5.addTask(createTask("PicoCTF", "Beginner-friendly, permanent challenges. Start competing here. picoctf.org", TaskPriority.HIGH, TaskCategory.RESOURCE));
        phase5.addTask(createTask("LiveOverflow (YouTube)", "Best CTF explainer channel. Deep technical dives.", TaskPriority.HIGH, TaskCategory.RESOURCE));
        phase5.addTask(createTask("NahamSec (YouTube)", "Bug bounty + web hacking. Great real-world techniques.", TaskPriority.HIGH, TaskCategory.RESOURCE));
        phase5.addTask(createTask("IppSec (YouTube)", "HTB walkthroughs. Watch AFTER attempting the machine.", TaskPriority.MEDIUM, TaskCategory.RESOURCE));
        phase5.addTask(createTask("HackTricks", "Massive wiki covering every attack technique. Bookmark it. book.hacktricks.xyz", TaskPriority.CRITICAL, TaskCategory.RESOURCE));
        phase5.addTask(createTask("PayloadsAllTheThings", "Curated payloads for every web vulnerability type. GitHub.", TaskPriority.CRITICAL, TaskCategory.RESOURCE));
        phase5.addTask(createTask("OWASP Top 10", "The bible. Read full documentation for each vulnerability.", TaskPriority.CRITICAL, TaskCategory.RESOURCE));
        roadmap.addPhase(phase5);

        // Phase 6: CTF Battle Plan
        Phase phase6 = new Phase("CTF Battle Plan");
        phase6.setColorHex("#5F5E5A");
        phase6.setTimeEstimate("Every challenge");
        phase6.setOrderIndex(5);
        phase6.getTips().add("Always recon the full app BEFORE probing for vulnerabilities. Map first, attack second.");
        
        phase6.addTask(createTask("Step 1: Recon the Surface", "Spider the app, find all endpoints, parameters, forms, JS files before touching anything", TaskPriority.CRITICAL, TaskCategory.MILESTONE));
        phase6.addTask(createTask("Step 2: Identify Tech Stack", "Framework, language, server — different stacks mean different vuln priorities", TaskPriority.HIGH, TaskCategory.MILESTONE));
        phase6.addTask(createTask("Step 3: Find the Vuln Category", "CTF challenges are designed around one primary vuln — find the hint", TaskPriority.HIGH, TaskCategory.MILESTONE));
        phase6.addTask(createTask("Step 4: Manual First", "Probe each input manually in Burp Repeater before running any scanners", TaskPriority.CRITICAL, TaskCategory.MILESTONE));
        phase6.addTask(createTask("Step 5: Fuzz Intelligently", "When manual fails, use ffuf/Burp Intruder with targeted wordlists", TaskPriority.HIGH, TaskCategory.MILESTONE));
        phase6.addTask(createTask("Step 6: Check Source & Leaks", "View source, JS files, robots.txt, /.git, /.env, /backup endpoints", TaskPriority.HIGH, TaskCategory.MILESTONE));
        phase6.addTask(createTask("Step 7: Chain Vulnerabilities", "CTF flags often require chaining 2-3 vulns — SSRF→RCE, XSS→CSRF", TaskPriority.CRITICAL, TaskCategory.MILESTONE));
        phase6.addTask(createTask("Step 8: Read All Writeups", "After solving — read every writeup. Non-negotiable learning habit.", TaskPriority.HIGH, TaskCategory.MILESTONE));
        roadmap.addPhase(phase6);

        this.appData.addRoadmap(roadmap);
        this.appData.setLastOpenedRoadmapId(roadmap.getId());
    }

    private Task createTask(String title, String description, TaskPriority priority, TaskCategory category) {
        Task task = new Task(title);
        task.setDescription(description);
        task.setPriority(priority);
        task.setCategory(category);
        return task;
    }

    public void saveData() {
        try {
            this.appData.setLastSaved(LocalDateTime.now());
            File dataFile = new File(DATA_FILE);
            
            // Rotate backups
            rotateBackups();
            
            // Save current data
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(dataFile, this.appData);
        } catch (IOException e) {
            System.err.println("Failed to save data: " + e.getMessage());
        }
    }

    private void rotateBackups() {
        try {
            for (int i = BACKUP_COUNT - 1; i > 0; i--) {
                File oldBackup = new File(DATA_FILE + ".bak" + i);
                File newBackup = new File(DATA_FILE + ".bak" + (i + 1));
                if (oldBackup.exists()) {
                    Files.move(oldBackup.toPath(), newBackup.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            }
            
            File currentData = new File(DATA_FILE);
            if (currentData.exists()) {
                Files.copy(currentData.toPath(), new File(DATA_FILE + ".bak1").toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("Failed to rotate backups: " + e.getMessage());
        }
    }

    private void attemptRestoreFromBackup() {
        for (int i = 1; i <= BACKUP_COUNT; i++) {
            File backup = new File(DATA_FILE + ".bak" + i);
            if (backup.exists()) {
                try {
                    this.appData = objectMapper.readValue(backup, AppData.class);
                    System.out.println("Restored from backup: " + backup.getName());
                    return;
                } catch (IOException e) {
                    System.err.println("Failed to restore from backup " + i + ": " + e.getMessage());
                }
            }
        }
    }

    public void startAutoSave(long intervalSeconds) {
        autoSaveExecutor.scheduleAtFixedRate(
                this::saveData,
                intervalSeconds,
                intervalSeconds,
                TimeUnit.SECONDS
        );
    }

    public void stopAutoSave() {
        autoSaveExecutor.shutdown();
    }

    public AppData getAppData() {
        return appData;
    }

    public void setAppData(AppData appData) {
        this.appData = appData;
    }

    public void setOnDataChanged(Runnable callback) {
        this.onDataChanged = callback;
    }

    public void notifyDataChanged() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
        saveData();
    }

    public void saveNoteToFile(Note note) {
        try {
            Path notesDir = Paths.get(System.getProperty("user.home"), ".local/share/progress-tracker", "notes");
            Files.createDirectories(notesDir);
            Path noteFile = notesDir.resolve(note.getId() + ".txt");
            String content = "TITLE: " + note.getTitle() + "\n" +
                "CREATED: " + note.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "\n" +
                "UPDATED: " + note.getUpdatedAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "\n" +
                "────────────────────────────\n" +
                note.getContent();
            Files.writeString(noteFile, content, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            System.err.println("Failed to save note .txt file: " + e.getMessage());
        }
    }

    public void deleteNoteFile(String noteId) {
        try {
            Path noteFile = Paths.get(System.getProperty("user.home"), ".local/share/progress-tracker", "notes", noteId + ".txt");
            Files.deleteIfExists(noteFile);
        } catch (IOException e) {
            System.err.println("Failed to delete note .txt file: " + e.getMessage());
        }
    }
}
