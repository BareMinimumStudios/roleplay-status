"""Assemble source sets for the alternate Minecraft APIs."""
from modern import adapt
from legacy import legacy
import sys
from release_targets import resolve
from pathlib import Path
mc = sys.argv[1]
resolve(mc)
modern = mc != "1.20.1"
out = Path("build") / mc / "port"
for src, dest in [("src/main/kotlin","common"), ("src/main/java","common"), ("src/main/resources","resources"), ("fabric/src/main/kotlin","fabric"), ("neoforge/src/main/kotlin","neoforge" if modern else "forge")]:
    for p in Path(src).rglob("*"):
        if not p.is_file(): continue
        f = out / dest / p.relative_to(src)
        f.parent.mkdir(parents=True,exist_ok=True)
        if p.suffix in (".kt",".java"):
            s = p.read_text(encoding="utf8")
            if modern:
                s = adapt(s,p.name,mc)
            else:
                s=legacy(s,p.name)
            f.write_text(s,encoding="utf8")
        else:
            if p.name=="en_us.json" and modern:
                f.write_text(p.read_text(encoding="utf8").replace("key.categories.roleplay_status", "key.category.roleplay_status.main"),encoding="utf8")
            else:
                f.write_bytes(p.read_bytes())

# Run the shared Java fixtures against the selected game APIs.
for source in Path('src/test/java').rglob('*.java'):
    if source.stem not in {'ChatPolicyTest','DicePanelLayoutTest','DiceTest','SessionFeaturesTest',
                            'NameFormatTest','StatusCatalogTest','WaypointShareTest','StatusPayloadTest'}:
        continue
    text=source.read_text(encoding="utf8")
    if modern:
        text=text.replace("ResourceLocation","Identifier")
    else:
        if source.stem in {'NameFormatTest', 'StatusCatalogTest', 'WaypointShareTest'}:
            text=text.replace('.getFirst()', '.get(0)').replace('name.getSiblings().getLast()', 'name.getSiblings().get(name.getSiblings().size()-1)')
        text=text.replace('ResourceLocation.parse(', 'new ResourceLocation(')
        text=text.replace('RegistryFriendlyByteBuf','FriendlyByteBuf').replace('Unpooled.buffer(), RegistryAccess.EMPTY','Unpooled.buffer()')
    target=out/'tests'/source.name
    target.parent.mkdir(parents=True,exist_ok=True)
    target.write_text(text,encoding='utf8')
