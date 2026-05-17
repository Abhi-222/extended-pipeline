def call(Map config = [:]) {
    // 1. Extract configurations with sensible defaults
    def buildTool  = config.buildTool ?: "maven"       // Options: maven, gradle, npm
    def artifactId = config.artifactId ?: "my-app"
    def version    = config.version ?: "1.0.0"
    def repoUrl    = config.repoUrl ?: "http://nexus.internal"

    // 2. Build stage based on the tool used
    echo "Compiling and packaging application using ${buildTool}..."
    if (buildTool == "maven") {
        sh "mvn clean package -DskipTests"
    } else if (buildTool == "npm") {
        sh "npm run build"
        sh "tar -czf ${artifactId}-${version}.tar.gz dist/" // Package production files
    }

    // 3. Determine artifact path to upload
    def artifactPath = (buildTool == "maven") ? "target/${artifactId}-${version}.jar" : "${artifactId}-${version}.tar.gz"

    // 4. Push artifact to a remote registry using HTTP upload
    echo "Pushing artifact ${artifactPath} to repository..."
    withCredentials([usernamePassword(credentialsId: 'repo-creds', passwordVariable: 'REPO_PASS', usernameVariable: 'REPO_USER')]) {
        sh """
            curl -v -u "${REPO_USER}:${REPO_PASS}" \
            --upload-file ${artifactPath} \
            "${repoUrl}${artifactId}/${version}/${artifactId}-${version}."\$(echo ${artifactPath} | awk -F. '{print \$NF}')
        """
    }
}
