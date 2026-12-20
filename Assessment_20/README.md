# Payments Service – Day 20 Git Practical

A small plain-Java example used to demonstrate Git version-control tasks.

## Requirements
- Java JDK 8 or later
- Git
- VS Code (optional)

## Compile and run tests (Windows PowerShell)
```powershell
New-Item -ItemType Directory -Force out
javac -d out src/main/java/com/example/payments/*.java src/test/java/com/example/payments/*.java
java -cp out com.example.payments.RefundValidatorTest
```

Expected output:
```text
All RefundValidator checks passed.
```

See `PRACTICAL_GUIDE.md` for the complete Day 20 command-by-command exercise.
