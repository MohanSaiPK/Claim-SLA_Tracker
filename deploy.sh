#!/bin/bash

###############################################
# USER CONFIGURATION AREA
###############################################
TOMCAT_HOME="/home/mohansaikumar/tomct/apache-tomcat-9.0.113"
PROJECT_NAME="claimsla"

###############################################
# DO NOT EDIT ANYTHING BELOW THIS LINE
###############################################

echo "----------------------------------------"
echo "Building Maven project..."
echo "----------------------------------------"
mvn clean package || exit 1

WAR_FILE="target/${PROJECT_NAME}.war"

if [ ! -f "$WAR_FILE" ]; then
    echo "❌ ERROR: WAR file not found at $WAR_FILE"
    exit 1
fi

echo "----------------------------------------"
echo "Stopping Tomcat..."
echo "----------------------------------------"
$TOMCAT_HOME/bin/shutdown.sh 2>/dev/null
sleep 1

echo "----------------------------------------"
echo "Removing old deployment..."
echo "----------------------------------------"
rm -rf "$TOMCAT_HOME/webapps/${PROJECT_NAME}"
rm -f  "$TOMCAT_HOME/webapps/${PROJECT_NAME}.war"

echo "----------------------------------------"
echo "Deploying WAR to Tomcat..."
echo "----------------------------------------"
cp "$WAR_FILE" "$TOMCAT_HOME/webapps/"

echo "----------------------------------------"
echo "Starting Tomcat..."
echo "----------------------------------------"
$TOMCAT_HOME/bin/startup.sh

echo "----------------------------------------"
echo "Deployment complete!"
echo "👉 http://localhost:8080/${PROJECT_NAME}/faces/dashboard.xhtml"
echo "----------------------------------------"


###############################################
# For errors or issues, please check the Tomcat logs at:
###############################################
tail -200 /home/mohansaikumar/tomct/apache-tomcat-9.0.113/logs/catalina.out | grep -E "(ERROR|SEVERE|Exception|claimdetails|Claim Closed)" -n -A 5