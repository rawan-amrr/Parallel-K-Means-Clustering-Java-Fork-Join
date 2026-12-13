
import pandas as pd
import matplotlib.pyplot as plt

# Read benchmark results
df = pd.read_csv("results/benchmarks.csv")

# Check required columns
required = ["DatasetSize", "K", "Threads", "Speedup"]
missing = [col for col in required if col not in df.columns]

if missing:
    raise ValueError(f"Missing columns: {missing}")

# Keep parallel results only
df = df[df["Threads"] > 0].copy()
df["Speedup"] = pd.to_numeric(df["Speedup"], errors="coerce")
df = df.dropna(subset=["Speedup"])

# Average speedup for each dataset size and thread count
summary = (
    df.groupby(["DatasetSize", "Threads"])["Speedup"]
    .mean()
    .reset_index()
)

plt.figure(figsize=(10, 6))

for size in sorted(summary["DatasetSize"].unique()):
    data = summary[summary["DatasetSize"] == size]
    plt.plot(
        data["Threads"],
        data["Speedup"],
        marker="o",
        linewidth=2,
        label=f"{size:,} points"
    )

plt.axhline(y=1, linestyle="--", label="Sequential baseline")
plt.xlabel("Number of Threads")
plt.ylabel("Speedup")
plt.title("Sequential vs Parallel K-Means Performance")
plt.xticks(sorted(summary["Threads"].unique()))
plt.grid(True, alpha=0.3)
plt.legend()
plt.tight_layout()

output = "results/charts/performance_comparison.png"
plt.savefig(output, dpi=300, bbox_inches="tight")
plt.show()

print(f"Graph saved to: {output}")
