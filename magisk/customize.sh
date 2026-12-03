#!/sbin/sh
# Nothing Core (Vector) — Magisk module install script.
# This module only overlays files into /system via Magisk's systemless mount.
# No boot scripts are needed.

# Correct ownership/mode for the priv-app APK, the framework jar and the
# allowlist XML.
set_perm_recursive $MODPATH/system 0 0 0755 0644

ui_print " "
ui_print "- Nothing Core 1.0.0 installed."
ui_print "- Next step (in the Vector manager app): enable this module for"
ui_print "  com.nothing.launcher, com.nothing.weather and every other"
ui_print "  Nothing app you use, then reboot."
ui_print " "
