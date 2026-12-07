from pathlib import Path
src=Path(r"C:\xampp\htdocs\autoloc-api\docs\TP_AOP_Captures\extrait-console-reel.txt").read_text(encoding="utf-8").splitlines()
out=Path(r"C:\xampp\htdocs\autoloc-api\docs\TP_AOP_Captures")
groups={
"console-logging.txt": [0,1,2,3,4,5,6,7,8,9,24,25],
"console-performance.txt": [0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,24,25],
"console-exception.txt": [0,1,2,19,20,21,22,23,24,25],
}
for name,idxs in groups.items():
    (out/name).write_text("\n".join(src[i] for i in idxs)+"\n",encoding="utf-8")
print("Created three console extracts from the recorded real application output.")
