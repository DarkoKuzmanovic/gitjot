fun main() {
    val text = "<exclude domain=\"sharedpref\" path=\"secure_auth_prefs.xml\" />"
    println(text.contains("\"auth_prefs.xml\""))
}
