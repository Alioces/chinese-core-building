# -*- coding: utf-8 -*-
"""诊断脚本第二轮：对比 SIMPLE 与 FULL 档位下电话亭内部空间的可进入性，并找出模型门洞。"""
import json, math, os

MODEL_PATH = os.path.join("src", "main", "resources", "assets", "chinese-core-building",
                          "models", "block", "emergency_telephone_booth.json")
EPS = 1e-6
CENTER = 8.0


def rotate_corner(point, axis, radians, origin):
    x, y, z = point[0] - origin[0], point[1] - origin[1], point[2] - origin[2]
    cos, sin = math.cos(radians), math.sin(radians)
    if axis == "x":
        rx, ry, rz = x, y * cos - z * sin, y * sin + z * cos
    elif axis == "y":
        rx, ry, rz = x * cos + z * sin, y, -x * sin + z * cos
    else:
        rx, ry, rz = x * cos - y * sin, x * sin + y * cos, z
    return [rx + origin[0], ry + origin[1], rz + origin[2]]


def element_box(el):
    f, t = el["from"], el["to"]
    rot = el.get("rotation")
    if not rot or rot.get("angle", 0.0) == 0.0:
        return [f[0], f[1], f[2], t[0], t[1], t[2]]
    corners = []
    for fx in (f[0], t[0]):
        for fy in (f[1], t[1]):
            for fz in (f[2], t[2]):
                corners.append(rotate_corner([fx, fy, fz], rot["axis"],
                                             math.radians(rot["angle"]),
                                             rot.get("origin", [CENTER, CENTER, CENTER])))
    return [min(c[0] for c in corners), min(c[1] for c in corners), min(c[2] for c in corners),
            max(c[0] for c in corners), max(c[1] for c in corners), max(c[2] for c in corners)]


def overlap_or_touch(a_min, a_max, b_min, b_max):
    return min(a_max, b_max) >= max(a_min, b_min) - EPS


def connected(a, b):
    return (overlap_or_touch(a[0], a[3], b[0], b[3])
            and overlap_or_touch(a[1], a[4], b[1], b[4])
            and overlap_or_touch(a[2], a[5], b[2], b[5]))


def merge_connected(boxes, max_boxes=4):
    if len(boxes) <= max_boxes:
        return list(boxes)
    p = list(range(len(boxes)))

    def find(x):
        while p[x] != x:
            p[x] = p[p[x]]
            x = p[x]
        return x

    for i in range(len(boxes)):
        for j in range(i + 1, len(boxes)):
            if connected(boxes[i], boxes[j]):
                ra, rb = find(i), find(j)
                if ra != rb:
                    p[rb] = ra
    groups = {}
    for i, b in enumerate(boxes):
        r = find(i)
        if r not in groups:
            groups[r] = list(b)
        else:
            g = groups[r]
            for k in range(3):
                g[k] = min(g[k], b[k])
                g[k + 3] = max(g[k + 3], b[k + 3])
    return list(groups.values())


def rotate_box(b, deg):
    rad = math.radians(deg)
    cos, sin = math.cos(rad), math.sin(rad)
    minp = [float("inf")] * 3
    maxp = [-float("inf")] * 3
    for x in (b[0] - CENTER, b[3] - CENTER):
        for y in (b[1] - CENTER, b[4] - CENTER):
            for z in (b[2] - CENTER, b[5] - CENTER):
                rx, ry, rz = x * cos + z * sin, y, -x * sin + z * cos
                for k, v in enumerate((rx, ry, rz)):
                    minp[k] = min(minp[k], v)
                    maxp[k] = max(maxp[k], v)
    return [minp[0] + CENTER, minp[1] + CENTER, minp[2] + CENTER,
            maxp[0] + CENTER, maxp[1] + CENTER, maxp[2] + CENTER]


def fmt(b):
    return ("x[%.2f,%.2f] y[%.2f,%.2f] z[%.2f,%.2f]" % (b[0], b[3], b[1], b[4], b[2], b[5]))


def main():
    with open(MODEL_PATH, encoding="utf-8") as fh:
        model = json.load(fh)
    raw = [element_box(e) for e in model["elements"]]
    print("=== FULL 档位（25 个原盒）内部可进入性检查 ===")
    # 电话亭内部空间：掏空墙体后应为中心区域。采样多个体素点。
    sample_pts = [(11, 10, 11), (11, 15, 11), (11, 20, 11),
                  (11, 10, 18), (5, 10, 18), (17, 10, 18),
                  (11, 10, 14), (11, 10, 8), (11, 10, 5)]

    def world_boxes(deg):
        out = []
        for b in raw:
            rb = rotate_box(b, deg)
            rb[1] += 6
            rb[4] += 6
        # FULL：逐盒旋转+平移
        return [None]  # placeholder


    for deg in (0, 90, 180, 270):
        boxes = []
        for b in raw:
            rb = rotate_box(b, deg)
            rb[1] += 6
            rb[4] += 6
            boxes.append(rb)
        covered = []
        for px in sample_pts:
            hit = any(b[0] <= px[0] <= b[3] and b[1] <= px[1] <= b[4] and b[2] <= px[2] <= b[5]
                      for b in boxes)
            covered.append(not hit)  # not hit = 可进入
        print("旋转 %d° 可进入采样点数: %s" % (deg, sum(covered)), covered)

    # 找出"墙在哪"：哪些朝向是敞开的（判断哪个方向没有墙）
    print("\n=== 默认姿态下四周是否有墙（沿各方向射线探测墙体盒）===")
    center = 11.0
    hits = {}
    for label, (dx, dz) in {
        "前(+z, 朝向观察者侧)": (0, 1), "后(-z 背侧)": (0, -1),
        "右(+x)": (1, 0), "左(-x)": (-1, 0)}.items():
        found = 0
        for step in range(1, 9):
            px = 4.5 + center * 0 + center + dx * 0
        # 简化：统计该方向直线上的盒
        count = 0
        for b in raw:
            # 评估从中心向外的射线段是否与盒相交（阈值区域 1 格宽）
            if b[4] > 10 and b[1] < 24:  # 只要主墙中间高度
                if abs(dx) == 1:
                    if min(b[3], 12) >= max(b[0], 10) and 10 <= max(b[2], 10.5) and min(b[5], 11.5) >= 10:
                        if b[2] <= 11.5 and b[5] >= 10:
                            count += 1
                else:
                    if min(b[5], 12) >= max(b[2], 10) and b[0] <= 12 and b[3] >= 10:
                        count += 1
        hits[label] = count
    for k, v in hits.items():
        print(k, "墙盒数:", v)


if __name__ == "__main__":
    main()