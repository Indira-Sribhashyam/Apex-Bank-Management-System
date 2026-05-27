# compile_run.ps1
# Automates the compilation and execution of the Apex Bank Management System.

# Ensure output directory exists
if (-not (Test-Path "bin")) {
    New-Item -ItemType Directory -Path "bin" | Out-Null
}

Write-Host "Compiling source files..." -ForegroundColor Green
# Compile main entry point and its dependencies recursively
javac -d bin -sourcepath src src/com/bank/Main.java

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful! Running application..." -ForegroundColor Green
    # Run the application
    java -cp bin com.bank.Main
} else {
    Write-Host "Compilation failed with exit code $LASTEXITCODE." -ForegroundColor Red
}
