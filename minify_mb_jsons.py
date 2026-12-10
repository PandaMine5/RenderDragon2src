import json
import re
import argparse
import sys


def strip_comments(text):
    return re.sub(
        r'("(?:\\.|[^"\\])*")|//[^\r\n]*|/\*[\s\S]*?\*/',
        lambda m: m.group(1) if m.group(1) else "",
        text
    )


def process(data, remove_flags, remove_passes, remove_flags_per_pass):
    flags = data[4]
    flag_names = list(flags)
    removed = {i for i, name in enumerate(flag_names) if name in remove_flags}
    mapping = {old: new for new, old in enumerate(i for i in range(len(flag_names)) if i not in removed)}

    removed_flags_num = len(removed)
    removed_passes_num = 0
    removed_variants_num = 0

    data[4] = {n: v for n, v in flags.items() if n not in remove_flags}

    filtered_passes = []
    for shader_pass in data[9]:
        if shader_pass[0] in remove_passes:
            removed_passes_num += 1
            removed_variants_num += len(shader_pass[6])
            continue

        pass_remove = set(remove_flags) | remove_flags_per_pass.get(shader_pass[0], set())
        pass_drop = {i for i, n in enumerate(flag_names) if n in pass_remove}

        shader_pass[4] = {n: v for n, v in shader_pass[4].items() if n not in pass_remove}

        unique, filtered = set(), []
        for variant in shader_pass[6]:
            variant[1] = {
                str(mapping[int(i)]): v
                for i, v in variant[1].items()
                if int(i) not in pass_drop and int(i) in mapping
            }
            key = tuple(sorted(variant[1].items()))
            if key not in unique:
                unique.add(key)
                filtered.append(variant)

        removed_variants_num += len(shader_pass[6]) - len(filtered)
        shader_pass[6] = filtered
        filtered_passes.append(shader_pass)

    data[9] = filtered_passes
    return data, removed_flags_num, removed_passes_num, removed_variants_num


def is_uniform(e):
    return (isinstance(e, list) and len(e) == 4 and isinstance(e[0], str)
            and isinstance(e[1], int) and isinstance(e[2], int) and isinstance(e[3], list))


def remove_uniforms(node, names):
    count = 0
    if isinstance(node, list):
        if node and all(is_uniform(e) for e in node):
            before = len(node)
            node[:] = [e for e in node if e[0] not in names]
            count += before - len(node)
        else:
            for e in node:
                count += remove_uniforms(e, names)
    elif isinstance(node, dict):
        for v in node.values():
            count += remove_uniforms(v, names)
    return count


def parse_varying_precision(text):
    result = {}
    precision_values = {
        "lowp": 0, "mediump": 1, "highp": 2,
        "l": 0,    "m": 1,       "h": 2
    }

    for part in text.split(";"):
        part = part.strip()
        if not part:
            continue
        name, _, prec = part.partition("=")
        name, prec = name.strip(), prec.strip().lower()
        if prec in precision_values:
            result[name] = precision_values[prec]
        elif prec in ("0", "1", "2"):
            result[name] = int(prec)
        else:
            sys.exit(f"- Wrong precision for \"{name}\"")
    return result


def set_varying_precision(data, settings):
    changed, seen = 0, set()
    for v in data[5]:
        if v[0] in settings:
            v[5] = settings[v[0]]
            seen.add(v[0])
            changed += 1
    for name in settings.keys() - seen:
        print(f"- Varying \"{name}\" not found")
    return changed


parser = argparse.ArgumentParser()
parser.add_argument("-i", required=True, help="Input .material.json shader")
parser.add_argument("--remove-flags", default="", help='"Instancing,Fancy"')
parser.add_argument("--remove-passes", default="", help='"DepthOnlyAlphaTest,DepthOnlyOpaque"')
parser.add_argument("--remove-uniforms", default="", help='"LightDiffuseColorAndIlluminance,LightWorldSpaceDirection"')
parser.add_argument("--remove-flags-per-pass", default="", help='"Opaque=Dithering,Fancy;AlphaTest=Fancy;"')
parser.add_argument("--set-varying-precision", default="", help='"color0=lowp;texcoord0=mediump"')
args = parser.parse_args()

remove_flags_per_pass = {}
for part in args.remove_flags_per_pass.split(";"):
    if "=" in part:
        p, fl = part.split("=", 1)
        remove_flags_per_pass[p.strip()] = {x.strip() for x in fl.split(",") if x.strip()}

remove_flags = [x.strip() for x in args.remove_flags.split(",") if x.strip()]
remove_passes = [x.strip() for x in args.remove_passes.split(",") if x.strip()]
remove_uniforms_list = {x.strip() for x in args.remove_uniforms.split(",") if x.strip()}

with open(args.i, "r", encoding="utf-8") as f:
    data = json.loads(strip_comments(f.read()))

data, removed_flags_num, removed_passes_num, removed_variants_num = process(
    data, remove_flags, remove_passes, remove_flags_per_pass)
removed_uniforms_num = remove_uniforms(data, remove_uniforms_list) if remove_uniforms_list else 0

varyings_num = 0
if args.set_varying_precision:
    varyings_num = set_varying_precision(data, parse_varying_precision(args.set_varying_precision))

with open(args.i, "w", encoding="utf-8") as f:
    json.dump(data, f, indent=None, separators=(",", ":"))

print(f"Flags: -{removed_flags_num}, Passes: -{removed_passes_num}, "
      f"Variants: -{removed_variants_num}, Uniforms: -{removed_uniforms_num}, "
      f"Varyings changed: {varyings_num}")