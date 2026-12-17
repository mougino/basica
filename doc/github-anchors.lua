local seen = {}

local function github_slug(text)
  local s = text:lower()
  s = s:gsub("[^%w%s%-_]", "")
  s = s:gsub("%s+", "-")
  local count = seen[s] or 0
  seen[s] = count + 1
  if count > 0 then
    return s .. "-" .. tostring(count)
  end
  return s
end

function Header(el)
  el.identifier = github_slug(pandoc.utils.stringify(el))
  return el
end
