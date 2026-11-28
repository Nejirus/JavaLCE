"""Record original field text colors, frame countdown and console display transfer evidence."""
from pathlib import Path
import json,hashlib,struct,sys
from lce_swf import Movie,frames,swf,rect,string
root=Path(__file__).resolve().parents[1];reference=Path(sys.argv[1]);media=reference/'Minecraft.Client/Common/Media'
sha=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
colors={}
for filename,kind in [('skinGraphics.swf','sd'),('skinHDGraphics.swf','hd')]:
 movie=Movie(media/filename);identifiers={}
 for symbol in ['FJ_TextInput','FJ_TextInput_Small']:
  node=frames(movie.defs[movie.names[symbol]][1])[0]['nodes'][0]
  identifiers[node['id']]=symbol
 colors[kind]={}
 for tag,data in swf(media/filename)['tags']:
  if tag!=37:continue
  identifier=struct.unpack_from('<H',data)[0]
  if identifier not in identifiers:continue
  bounds,index=rect(data,2);flags1,flags2=data[index:index+2];index+=2
  if flags1&1:index+=2
  if flags2&128:_,index=string(data,index)
  if flags1&1:index+=2
  assert flags1&4
  rgba=list(data[index:index+4]);assert rgba==[255,255,255,255]
  colors[kind][identifiers[identifier]]={'edit_text_id':identifier,'rgba':rgba}
resource=root/'src/main/resources/assets/legacyconsole/input_display.json'
resource.write_text(json.dumps({'text_input':colors,'menu_countdown':{'unit':'presented_frame','count':10,'clear_on_next_check':True,'sticks_gated':True,'gameplay_actions_gated':True},'gamma':{'minimum':0,'maximum':100,'default':50,'pack_multiplier':327.68,'normalize':32768,'scale':1.5,'offset':0.5}},indent=2)+'\n')
paths=['Minecraft.Client/Input.cpp','Minecraft.Client/Common/UI/UIController.cpp','Minecraft.Client/Windows64/Windows64_Minecraft.cpp','Minecraft.Client/Orbis/Orbis_Minecraft.cpp','Minecraft.Client/Orbis/4JLibs/inc/4J_Input.h','Minecraft.Client/Orbis/4JLibs/Libs/4J_Input.a','Minecraft.Client/Orbis/4JLibs/Libs/4J_Render.a','Minecraft.Client/Common/Consoles_App.cpp','Minecraft.Client/Common/UI/UIScene_SettingsGraphicsMenu.cpp','Minecraft.Client/Common/Media/skinGraphics.swf','Minecraft.Client/Common/Media/skinHDGraphics.swf']
manifest={'repository':'https://github.com/chrisGrando/MinecraftLCE-7thGen','revision':'acff48c2c7e18406fd6000b56945746ca9a6eb69','assets':[],'sources':[{'path':p,'sha256':sha(reference/p)} for p in paths],'data':[{'destination':resource.relative_to(root).as_posix(),'sha256':sha(resource)}],'compiled_evidence':{'input':'Orbis CInput::GetJoypadStick_LX/LY check the per-pad menu flag at +0x350 and return zero; CInput::GetValue gates game action indices while preserving menu actions.','gamma':'Orbis Renderer::UpdateGamma uses packed/32768 * 1.5 + 0.5, then reciprocal; source values are unsigned short(percent * 327.68f).'},'ports':['White field text comes from the original DefineEditText RGBA, not a replacement palette.','Ten presented-frame countdown follows the complete UIController/platform loop/input-library path; held-confirm protection remains.','LCE Look 1.1.3 explicitly delegates its world gamma when the mod can apply the same transfer once after all world/HUD/menu rendering. Standalone shaderpacks keep their world final pass.']}
(root/'LCE-INPUT-DISPLAY.json').write_text(json.dumps(manifest,indent=2)+'\n')
print('Verified original SD/HD white field text and recorded full input/display sources')
