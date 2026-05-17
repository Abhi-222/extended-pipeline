def call(Map config = [:]) {
    echo "Starting GitLeaks Scan..."
    sh "gitleaks detect --source=. --verbose --report-path=gitleaks-report.json"
}
