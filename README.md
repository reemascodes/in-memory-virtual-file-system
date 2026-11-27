# In-Memory Virtual File System

A simple file system simulator written in Java for my Data Structures course. It simulates folders and files in memory using a tree structure and Object-Oriented Programming.

## What it does
- Creates and deletes files and folders
- Lets you move through folders and check paths
- Moves and searches for files and directories
- Uses `Node`, `Directory`, and `File` classes to organize everything

## Files
- `src/Main.java` - runs the program and handles user commands
- `src/FileSystem.java` - handles the tree structure and file operations
- `src/Node.java` - parent class for files and folders
- `src/Directory.java` - represents a folder that can hold other files/folders
- `src/File.java` - represents a file

## How to run
Compile and run from the terminal:
```bash
javac src/*.java
java -cp src Main
