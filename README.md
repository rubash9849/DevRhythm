````markdown
# DevRhythm

DevRhythm is a lightweight PyCharm/IntelliJ plugin for tracking active and idle programming behavior during normal IDE use. It is designed for research and educational contexts where instructors or researchers want to better understand students' programming rhythms without collecting source code or typed content.

DevRhythm measures activity using only keystroke and mouse-click timing. It does **not** record source code, typed text, screenshots, file contents, or clipboard contents.

## Purpose

DevRhythm is part of an ongoing research initiative at Utah State University led by Dr. John Edwards and developed by Rubash Mali. The project focuses on studying programming behavior, time-on-task, and self-regulated learning patterns in computing education.

DevRhythm helps make visible patterns such as:

- Active vs. idle programming time
- Break frequency and duration
- Mini-session structure
- Assignment work distribution
- Programming rhythm and session fragmentation

## Features

- Tracks active and idle programming behavior in real time
- Uses a five-minute inactivity threshold to distinguish active work from breaks
- Displays a lightweight status-bar widget with active/idle state
- Shows total active time and active time in the last 30 minutes
- Allows users to hide/show the status-bar widget using the IDE status-bar widget menu
- Includes `Tools → DevRhythm → About DevRhythm` for plugin information
- Stores data locally in a project-level `.devrhythm` folder
- Writes a single CSV file: `*_idle_stats.csv`
- Works across supported JetBrains IDEs, including PyCharm and IntelliJ IDEA
- Compatible with JetBrains IDE builds `241` through `262.*`

## Data and Privacy

DevRhythm is content-free. It records timing-based interaction summaries only.

The plugin does **not** collect:

- Source code
- Typed text
- Screenshots
- File contents
- Clipboard contents
- Network-transmitted activity logs

All generated data is stored locally inside the project folder:

```text
.devrhythm/
````

The main output file is:

```text
<username>_<project>_idle_stats.csv
```

## Installation

### From JetBrains Marketplace

DevRhythm is available on the JetBrains Marketplace:

https://plugins.jetbrains.com/plugin/28806-devrhythm

### From Disk

1. Download the latest DevRhythm plugin ZIP.
2. Open PyCharm or IntelliJ IDEA.
3. Go to `Settings → Plugins`.
4. Click the gear icon.
5. Choose `Install Plugin from Disk...`.
6. Select the DevRhythm ZIP file.
7. Restart the IDE.

## Usage

After installation, open a project in PyCharm or IntelliJ IDEA. DevRhythm will automatically start tracking timing-based activity for that project.

The status bar shows:

```text
● Active Time: 3min (3min of last 30 mins)
```

A green dot means active, and a red dot means idle.

Click the DevRhythm status-bar widget to open plugin information. If the widget is hidden, use:

```text
Tools → DevRhythm → About DevRhythm
```

## Development Team

Developed by **Rubash Mali** under the supervision of **Dr. John Edwards** at Utah State University.

## Contact

For academic or research inquiries:

[john.edwards@usu.edu](mailto:john.edwards@usu.edu)

```
```
