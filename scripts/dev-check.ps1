$ErrorActionPreference = "Stop"

Write-Host "Checking local toolchain..."
git --version
java -version
mvn -version
node --version
npm.cmd --version

Write-Host "Done."
