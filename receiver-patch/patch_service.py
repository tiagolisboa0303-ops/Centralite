"""Inject only two service lifecycle hooks into the pinned legacy receiver."""
import pathlib
import re
import sys

decoded = pathlib.Path(sys.argv[1])
matches = list(decoded.glob("smali*/dev/imirror/receiver/service/MirrorService.smali"))
assert len(matches) == 1, f"Expected exactly one MirrorService, got {matches}"
path = matches[0]
source = path.read_text()
assert "Lpatch/FusionMediaBridge;" not in source, "Already patched"
# Validate the actual compiled package/method signatures before injecting reflection shim.
assert re.search(r"(?m)^\.method public final getNowPlaying\(\)Lkotlinx/coroutines/flow/StateFlow;", source), "Missing now-playing StateFlow getter"
assert re.search(r"(?m)^\.method public final sendAirPlayRemoteCommand\(Ljava/lang/String;\)V", source), "Missing DACP command method"
for method, shim in [("onCreate", "attach"), ("onDestroy", "detach")]:
    pattern = rf"(?ms)(^\.method public {method}\(\)V\n.*?^\s*invoke-super\s+\{{p0\}},\s+Landroid/app/Service;->{method}\(\)V[^\n]*\n)"
    source, count = re.subn(pattern, lambda m: m.group(1) +
        f"\n    invoke-static {{p0}}, Lpatch/FusionMediaBridge;->{shim}(Landroid/app/Service;)V\n",
        source, count=1)
    assert count == 1, f"Missing exact lifecycle hook {method}"
# Ensure reflection-required properties really exist in this APK.
now = list(decoded.glob("smali*/dev/imirror/receiver/airplay/NowPlayingInfo.smali"))
assert len(now) == 1
for getter in ("getTitle", "getArtist", "getAlbum", "getSenderName", "getArtwork"):
    assert re.search(rf"(?m)^\.method public final {getter}\(\)", now[0].read_text()), getter
ar = list(decoded.glob("smali*/dev/imirror/receiver/airplay/AirPlayReceiver.smali"))
assert len(ar) == 1 and re.search(r"(?m)^\.field .*audioServer:", ar[0].read_text()), "Missing stream state"
assert re.search(r"(?m)^\.field .*airPlayReceiver:", source), "Missing receiver field"
path.write_text(source)
print("Pinned v16 service, now-playing, transport and stream signatures validated.")
