-- REAPER Surface — validação local da API
-- Somente leitura: não altera projeto, faixas, FX ou roteamento.
local required = {
  "CountTracks", "GetTrack", "GetMasterTrack", "GetTrackGUID",
  "GetTrackName", "GetMediaTrackInfo_Value", "TrackFX_GetCount",
  "TrackFX_GetNumParams", "TrackFX_GetParamName",
  "TrackFX_GetParamNormalized", "TrackFX_GetFormattedParamValue",
  "TrackFX_GetPreset", "TrackFX_GetPresetIndex", "TrackFX_NavigatePresets",
  "GetTrackNumSends", "GetTrackSendInfo_Value", "Track_GetPeakInfo",
  "GetPlayState", "GetPlayPosition", "Master_GetTempo",
  "format_timestr_pos", "EnumProjects"
}
local missing = {}
for _, name in ipairs(required) do
  if type(reaper[name]) ~= "function" then missing[#missing+1] = name end
end

local lines = {}
local function add(s) lines[#lines+1] = tostring(s) end
add("REAPER Surface — relatório de validação")
add("REAPER: " .. tostring(reaper.GetAppVersion and reaper.GetAppVersion() or "versão não identificada"))
add("Data/hora: " .. os.date("%Y-%m-%d %H:%M:%S"))
add("Faixas: " .. tostring(reaper.CountTracks(0)))
add("FX API: " .. ( #missing == 0 and "OK" or "INCOMPLETA"))
if #missing > 0 then add("Funções ausentes: " .. table.concat(missing, ", ")) end

local function inspect_track(track, label)
  if not track then add(label .. ": não disponível"); return end
  local _, name = reaper.GetTrackName(track, "")
  add(label .. ": " .. tostring(name or ""))
  local fxcount = reaper.TrackFX_GetCount(track)
  add("  FX: " .. tostring(fxcount))
  for fx=0,fxcount-1 do
    local _, fxname = reaper.TrackFX_GetFXName(track, fx, "")
    local okPreset, preset = reaper.TrackFX_GetPreset(track, fx)
    local presetIndex, presetCount = reaper.TrackFX_GetPresetIndex(track, fx)
    add(string.format("  FX %d: %s | preset=%s | índice=%s | total=%s",
      fx+1, tostring(fxname or ""), tostring(okPreset and preset or "(sem preset)"),
      tostring(presetIndex), tostring(presetCount)))
  end
  add("  Sends: " .. tostring(reaper.GetTrackNumSends(track, 0)))
  add("  Receives: " .. tostring(reaper.GetTrackNumSends(track, -1)))
end

if #missing == 0 then
  inspect_track(reaper.GetMasterTrack(0), "MASTER")
  for i=0, math.min(reaper.CountTracks(0)-1, 7) do
    inspect_track(reaper.GetTrack(0,i), "Faixa " .. tostring(i+1))
  end
end

local report = table.concat(lines, "\n")
reaper.ShowConsoleMsg(report .. "\n\n")
local path = reaper.GetResourcePath() .. package.config:sub(1,1) .. "REAPER_Surface_API_Check.txt"
local f = io.open(path, "w")
if f then f:write(report); f:close(); reaper.ShowMessageBox("Relatório salvo em:\n" .. path, "REAPER Surface", 0)
else reaper.ShowMessageBox("Não foi possível salvar o relatório. Veja o console do REAPER.", "REAPER Surface", 0) end
