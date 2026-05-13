New Mexico: Search for Them All

Search for Them All is an interactive educational word search game built with Kotlin and Android XML. The app is designed to teach users about the biodiversity and geography of New Mexico through curated lists of endangered animals, native plants, and cities across the state.

Key Features

Dynamic Puzzle Engine
Unlike static word searches, the game generates a new grid on every playthrough. Words are procedurally placed in eight possible directions, including horizontal, vertical, diagonal, and reverse orientations.

Difficulty Scaling System
Supports multiple grid sizes (12×12, 15×15, and 18×18) that dynamically adjust based on user selection, allowing for both casual and advanced gameplay.

Advanced Touch Interaction
Implements a custom touch listener that allows users to draw paths across the grid. The system provides real-time visual feedback and locks movement into valid directional paths for consistent selection behavior.

Educational Content Integration
Includes curated datasets focused on New Mexico’s ecology and geography:

Endangered Animals (e.g., Mexican Wolf, Gila Chub)
Native Flora (e.g., Desert Marigold, Sandia Sage)
Geography (major cities and historical locations across the state)

Automated Word Detection System
Real-time input tracking builds user selections dynamically and checks both forward and reverse strings against the active word bank.

Technical Deep Dive
Procedural Generation Algorithm

The core of the application is a word placement system designed to maximize variability while preventing conflicts. It uses a shuffle-and-validate strategy:

Generates all possible grid coordinates
Randomizes directions and positions to ensure non-repetitive layouts
Validates word placement to prevent overwriting existing letters unless they match
Fills remaining empty spaces with randomly generated characters

This approach ensures each puzzle instance is unique while remaining solvable.

Touch Pathfinding System

User interaction is handled through coordinate-based gesture tracking. By monitoring ACTION_DOWN and ACTION_MOVE events, the system determines the intended direction of selection and locks input into a straight line. This creates a smooth, “snapping” selection behavior similar to professional word puzzle games.

Screenshots

Menu
<img width="392" height="793" alt="Screenshot 2026-05-12 202547" src="https://github.com/user-attachments/assets/e49741cd-a545-43dd-a9fd-333974185429" />
Easy Mode (12×12)
<img width="379" height="784" alt="Screenshot 2026-05-12 202600" src="https://github.com/user-attachments/assets/94d1e02f-c8cf-4b0b-a72a-dda976243211" />
Median Mode (15×15)
<img width="383" height="773" alt="Screenshot 2026-05-12 202614" src="https://github.com/user-attachments/assets/b6d2c110-3a61-4f9f-95de-48fa6cd8c2ec" />
Hard Mode (18×18)
<img width="398" height="784" alt="Screenshot 2026-05-12 202625" src="https://github.com/user-attachments/assets/1df92d97-1f67-496a-890d-362ef96224f8" />

Installation & Setup

Clone the repository:

git clone https://github.com/CodingwithAJT/NewMexicoWordSearch.git

Open the project in Android Studio.

Sync Gradle and run the application on an emulator or physical device (API 21+).

Developer,
Andrew To
