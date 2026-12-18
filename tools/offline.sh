#!/usr/bin/env bash
set -eu
test "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = 1
adb shell svc wifi disable
adb shell svc data disable
sleep 3
adb shell dumpsys connectivity > connectivity.txt
grep -i 'Active default network' connectivity.txt
grep -Eiq 'Active default network: (none|null|-1)' connectivity.txt
