-- REAPER Surface PRO Bridge
-- Medidores, Master, FX, presets, Sends/Receives e transporte.
local root=(os.getenv("APPDATA") or reaper.GetResourcePath()).."\\REAPER_Surface"
local data=root.."\\bridge\\data"
reaper.RecursiveCreateDirectory(data,0)
local snapfile,cmdfile=data.."\\snapshot.json",data.."\\commands.tsv"
local lastwrite=0
local function readall(p) local f=io.open(p,"r");if not f then return nil end;local s=f:read("*a");f:close();return s end
local function writeall(p,s) local f=io.open(p,"w");if not f then return false end;f:write(s);f:close();return true end
local function esc(s) return tostring(s or ""):gsub("\\","\\\\"):gsub('"','\\"'):gsub("\n","\\n"):gsub("\r","\\r") end
local function q(s) return '"'..esc(s)..'"' end
local function n(v) if not v or v~=v or v==math.huge or v==-math.huge then return "0" end;return string.format("%.6f",v) end
local function b(v) return v and "true" or "false" end
local function tn(t) local _,s=reaper.GetTrackName(t,"");return s or "Track" end
local function db(v) if not v or v<=0.000001 then return -60 end;return math.max(-60,20*math.log(v,10)) end
local function meter(t)
 local l=reaper.Track_GetPeakInfo(t,0) or 0;local r=reaper.Track_GetPeakInfo(t,1) or 0
 return '"meter":{"l":'..n(l)..',"r":'..n(r)..',"ldb":'..n(db(l))..',"rdb":'..n(db(r))..'}'
end
local function fxjson(t)
 local out={}
 for j=0,reaper.TrackFX_GetCount(t)-1 do
  local ps={}
  for k=0,reaper.TrackFX_GetNumParams(t,j)-1 do
   local _,pn=reaper.TrackFX_GetParamName(t,j,k);local v=reaper.TrackFX_GetParamNormalized(t,j,k);local _,fmt=reaper.TrackFX_GetFormattedParamValue(t,j,k)
   ps[#ps+1]='{"index":'..k..',"name":'..q(pn)..',"normalized":'..n(v)..',"display":'..q(fmt)..'}'
  end
  local _,preset=reaper.TrackFX_GetPreset(t,j,"")
  local pidx,pcount=reaper.TrackFX_GetPresetIndex(t,j,0)
  local _,name=reaper.TrackFX_GetFXName(t,j,"")
  local vendor="Outro";local low=(name or ""):lower()
  if low:find("waves") or low:find("wave") then vendor="Waves" elseif low:find("fabfilter") then vendor="FabFilter" elseif low:find("rea") or low:find("js:") then vendor="Cockos/JSFX" end
  out[#out+1]='{"index":'..j..',"name":'..q(name)..',"vendor":'..q(vendor)..',"enabled":'..b(reaper.TrackFX_GetEnabled(t,j))..',"preset":'..q(preset or "")..',"presetIndex":'..n(pidx or -1)..',"presetCount":'..n(pcount or 0)..',"parameters":['..table.concat(ps,",")..']}'
 end
 return '['..table.concat(out,",")..']'
end
local function sends(t,cat)
 local out={}
 for i=0,reaper.GetTrackNumSends(t,cat)-1 do
  local dest=reaper.GetTrackSendInfo_Value(t,cat,i,"P_DESTTRACK")
  out[#out+1]='{"index":'..i..',"destGuid":'..q(dest and reaper.GetTrackGUID(dest) or "")..',"name":'..q(dest and tn(dest) or "Hardware Output")..',"volume":'..n(reaper.GetTrackSendInfo_Value(t,cat,i,"D_VOL"))..',"pan":'..n(reaper.GetTrackSendInfo_Value(t,cat,i,"D_PAN"))..',"mute":'..b(reaper.GetTrackSendInfo_Value(t,cat,i,"B_MUTE")>0)..'}'
 end
 return '['..table.concat(out,",")..']'
end
local function trackjson(t,i,master)
 local guid=master and "MASTER" or reaper.GetTrackGUID(t)
 return '{"guid":'..q(guid)..',"index":'..i..',"name":'..q(master and "MASTER" or tn(t))..',"volume":'..n(reaper.GetMediaTrackInfo_Value(t,"D_VOL"))..',"pan":'..n(reaper.GetMediaTrackInfo_Value(t,"D_PAN"))..',"mute":'..b(reaper.GetMediaTrackInfo_Value(t,"B_MUTE")>0)..',"solo":'..b(reaper.GetMediaTrackInfo_Value(t,"I_SOLO")>0)..',"arm":'..b(reaper.GetMediaTrackInfo_Value(t,"I_RECARM")>0)..','..meter(t)..',"fx":'..fxjson(t)..',"sends":'..sends(t,0)..',"receives":'..sends(t,-1)..'}'
end
local function build()
 local ts={};for i=0,reaper.CountTracks(0)-1 do ts[#ts+1]=trackjson(reaper.GetTrack(0,i),i,false) end
 local m=reaper.GetMasterTrack(0);local _,project=reaper.EnumProjects(-1,"");local state=reaper.GetPlayState();local pos=reaper.GetPlayPosition()
 return '{"connected":true,"session":{"project":'..q(project or "")..',"tempo":'..n(reaper.Master_GetTempo())..',"playing":'..b(state%2==1)..',"recording":'..b(math.floor(state/4)%2==1)..',"position":'..n(pos)..',"positionText":'..q(reaper.format_timestr_pos(pos,"",0))..',"length":'..n(reaper.GetProjectLength(0))..'},"master":'..trackjson(m,-1,true)..',"tracks":['..table.concat(ts,",")..'],"updated":'..os.time()..'}'
end
local function findtrack(g)
 if g=="MASTER" then return reaper.GetMasterTrack(0) end
 for i=0,reaper.CountTracks(0)-1 do local t=reaper.GetTrack(0,i);if reaper.GetTrackGUID(t)==g then return t end end
end
local function process()
 local raw=readall(cmdfile);if not raw or raw=="" then return end;writeall(cmdfile,"")
 for line in raw:gmatch("[^\r\n]+") do
  local f={};for v in (line.."\t"):gmatch("(.-)\t") do f[#f+1]=v end
  local typ,guid=f[2],f[3];local a,c,val=tonumber(f[4]),tonumber(f[5]),f[6]
  local t=guid and guid~="" and findtrack(guid) or nil;local truth=val=="true" or val=="1"
  if typ=="transport.play" then reaper.OnPlayButton()
  elseif typ=="transport.pause" then reaper.OnPauseButton()
  elseif typ=="transport.stop" then reaper.OnStopButton()
  elseif typ=="transport.record" then reaper.OnRecordButton()
  elseif t and typ=="track.volume" then reaper.SetMediaTrackInfo_Value(t,"D_VOL",tonumber(val) or 1)
  elseif t and typ=="track.pan" then reaper.SetMediaTrackInfo_Value(t,"D_PAN",tonumber(val) or 0)
  elseif t and typ=="track.mute" then reaper.SetMediaTrackInfo_Value(t,"B_MUTE",truth and 1 or 0)
  elseif t and typ=="track.solo" then reaper.SetMediaTrackInfo_Value(t,"I_SOLO",truth and 1 or 0)
  elseif t and typ=="track.arm" then reaper.SetMediaTrackInfo_Value(t,"I_RECARM",truth and 1 or 0)
  elseif t and typ=="fx.enabled" then reaper.TrackFX_SetEnabled(t,a or 0,truth)
  elseif t and typ=="fx.parameter" then reaper.TrackFX_SetParamNormalized(t,a or 0,c or 0,tonumber(val) or 0)
  elseif t and typ=="fx.preset.prev" then reaper.TrackFX_NavigatePresets(t,a or 0,-1)
  elseif t and typ=="fx.preset.next" then reaper.TrackFX_NavigatePresets(t,a or 0,1)
  elseif t and typ=="fx.preset.set" then reaper.TrackFX_SetPreset(t,a or 0,val or "")
  elseif t and typ=="routing.send.volume" then reaper.SetTrackSendInfo_Value(t,0,a or 0,"D_VOL",tonumber(val) or 1)
  elseif t and typ=="routing.send.pan" then reaper.SetTrackSendInfo_Value(t,0,a or 0,"D_PAN",tonumber(val) or 0)
  elseif t and typ=="routing.send.mute" then reaper.SetTrackSendInfo_Value(t,0,a or 0,"B_MUTE",truth and 1 or 0)
  elseif t and typ=="routing.send.remove" then reaper.RemoveTrackSend(t,0,a or 0)
  elseif t and typ=="routing.send.add" then local dest=findtrack(val);if dest and dest~=t then reaper.CreateTrackSend(t,dest) end
  elseif t and typ=="routing.receive.volume" then reaper.SetTrackSendInfo_Value(t,-1,a or 0,"D_VOL",tonumber(val) or 1)
  elseif t and typ=="routing.receive.mute" then reaper.SetTrackSendInfo_Value(t,-1,a or 0,"B_MUTE",truth and 1 or 0) end
 end
 reaper.UpdateArrange()
end
local function loop()
 process();local now=reaper.time_precise()
 if now-lastwrite>=0.25 then writeall(snapfile,build());lastwrite=now end
 reaper.defer(loop)
end
reaper.ShowConsoleMsg("REAPER Surface PRO Bridge ativo: medidores, Master, FX e presets.\n")
loop()
