echo "Checking AndroidManifest..."
cat app/src/main/AndroidManifest.xml | grep allowBackup

echo "Checking backup_rules.xml..."
cat app/src/main/res/xml/backup_rules.xml

echo "Checking data_extraction_rules.xml..."
cat app/src/main/res/xml/data_extraction_rules.xml
