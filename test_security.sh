#!/bin/bash
echo "Check AndroidManifest.xml"
grep allowBackup app/src/main/AndroidManifest.xml
echo "Check backup_rules.xml"
cat app/src/main/res/xml/backup_rules.xml
echo "Check data_extraction_rules.xml"
cat app/src/main/res/xml/data_extraction_rules.xml
