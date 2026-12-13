
#!/bin/bash

echo "================================"
echo "     Grading Application"
echo "================================"

# Move to the directory containing this script
cd "$(dirname "$0")"

# Create output folder if it doesn't exist
mkdir -p bin

echo "Compiling Java files..."

# Find all Java source files
find src -name "*.java" > sources.txt

# Compile the project
javac -cp "lib/sqlite-jdbc-3.54.1.0.jar" -d bin @sources.txt

if [ $? -ne 0 ]; then
    echo ""
    echo "Compilation failed!"
    rm -f sources.txt
    exit 1
fi

if [ -d "src/icons" ]; then
    cp -R src/icons bin/
fi  

echo ""
echo "Starting application..."

# Run the application
java -cp "bin:lib/sqlite-jdbc-3.54.1.0.jar" Main

rm -f sources.txt
