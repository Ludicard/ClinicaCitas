"""Dibuja el grafo de flujo de calcularBloquesLibres (capturas/27_grafo_flujo.png)."""
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import FancyArrowPatch, Circle

pos = {1:(0,0), 2:(0,-1), 3:(2.6,-1), 4:(0,-2), 5:(0,-3), 6:(0,-4), 7:(0,-5), 8:(0,-6),
       9:(0,-7), 10:(-0.9,-8), 11:(0,-9), 12:(1.3,-3), 13:(2.6,-10)}
decision = {2,5,6,8,9}
edges = [(1,2,0),(2,3,0),(2,4,0),(3,13,0),(4,5,0),(5,6,0),(5,12,0),(6,5,-0.9),(6,7,0),
         (7,8,0),(8,9,0),(8,5,-0.55),(9,10,0),(9,11,0),(10,11,0),(11,8,0.55),(12,13,0)]
labels = {(2,3):"V",(2,4):"F",(5,6):"sí",(5,12):"no",(6,5):"V",(6,7):"F",(8,9):"V",(8,5):"F",
          (9,10):"V",(9,11):"F"}
R = 0.26
fig, ax = plt.subplots(figsize=(6.2, 9.6), dpi=200)
for a,b,rad in edges:
    p = FancyArrowPatch(pos[a], pos[b], connectionstyle=f"arc3,rad={rad}", arrowstyle="-|>",
                        mutation_scale=13, lw=1.2, color="#333333", shrinkA=R*72*1.05, shrinkB=R*72*1.05)
    ax.add_patch(p)
    if (a,b) in labels:
        (x1,y1),(x2,y2) = pos[a],pos[b]
        mx,my = (x1+x2)/2,(y1+y2)/2
        off = {(2,3):(0,0.13),(2,4):(0.13,0),(5,6):(0.15,0),(5,12):(0,0.14),(6,5):(-0.62,0),
               (6,7):(0.13,0),(8,9):(0.13,0),(8,5):(-1.05,0.2),(9,10):(-0.2,0.08),(9,11):(0.13,0.25)}[(a,b)]
        ax.text(mx+off[0], my+off[1], labels[(a,b)], fontsize=9, color="#B45F06", ha="center", va="center")
for n,(x,y) in pos.items():
    fc = "#FFF2CC" if n in decision else ("#D9EAD3" if n in (1,13) else "#EAF2FB")
    ec = "#B45F06" if n in decision else ("#38761D" if n in (1,13) else "#2F5D8A")
    ax.add_patch(Circle((x,y), R, fc=fc, ec=ec, lw=1.4, zorder=3))
    ax.text(x, y, str(n), ha="center", va="center", fontsize=11, fontweight="bold", zorder=4)
for txt,(x,y) in {"R1":(-0.2,-3.5),"R2":(-0.42,-5.0),"R3":(-0.33,-8.25),"R4":(0.33,-8.25),
                  "R5":(1.95,-5.0),"R6":(-1.6,-1.0)}.items():
    ax.text(x, y, txt, fontsize=10, color="#7F7F7F", style="italic", ha="center", va="center")
ax.set_xlim(-2.1, 3.2); ax.set_ylim(-10.6, 0.5); ax.set_aspect("equal"); ax.axis("off")
plt.tight_layout(); plt.savefig("capturas/27_grafo_flujo.png", facecolor="white")
