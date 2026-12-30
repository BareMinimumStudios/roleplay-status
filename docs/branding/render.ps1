$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Drawing
$dir=$PSScriptRoot
$media="$dir/../media"
$out=Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid())
New-Item -ItemType Directory -Path $out | Out-Null
# Decode the renderer's final frame and the original screenshot inputs.
@'
const sharp=require("sharp"), [media,out]=process.argv.slice(2);
(async()=>{
 for(const name of ["dice-shapes","tab-standard-original","tab-colorblind-ooc-original","tab-colorblind-open-rp-original"]){
  const src=media+"/"+name+".webp";
  const pages=(await sharp(src).metadata()).pages || 1;
  await sharp(src,{page:pages-1}).png().toFile(out+"/"+name+".png");
 }
})();
'@ | node - $media $out
if ($LASTEXITCODE) { throw 'Install sharp before rendering.' }
function Paint-Box($x,$y,$w,$h,$color){
 $brush=[Drawing.SolidBrush]::new([Drawing.ColorTranslator]::FromHtml('#'+$color))
 $g.FillRectangle($brush,$x,$y,$w,$h)
 $brush.Dispose()
}
function Set-Lettering($line,$size,$style,$cx,$cy,$color){
 $path=[Drawing.Drawing2D.GraphicsPath]::new()
 $font=[Drawing.FontFamily]::new('Georgia')
 $path.AddString($line,$font,[int]$style,$size,[Drawing.PointF]::new(0,0),[Drawing.StringFormat]::GenericTypographic)
 $bounds=$path.GetBounds()
 $g.TranslateTransform(($cx-$bounds.X-$bounds.Width/2),($cy-$bounds.Y-$bounds.Height/2))
 $brush=[Drawing.SolidBrush]::new([Drawing.ColorTranslator]::FromHtml('#'+$color))
 $g.FillPath($brush,$path)
 $g.ResetTransform()
 $brush.Dispose()
 $path.Dispose()
 $font.Dispose()
}
$ink='251920'
$frame='664049'
$ivory='F5E6CA'
$leaf='FFB282'
function Draw-Emblem($left,$top,$scale){
 $g.TranslateTransform($left,$top)
 $g.ScaleTransform($scale,$scale)
 Paint-Box 0 0 32 32 $ink
 Paint-Box 1 1 30 30 $frame
 Paint-Box 2 2 28 28 $ink
 # A natural twenty, drawn on the same grid as the other studio emblems.
 $rows=@(
 '          ++          ',
 '        ++rr++        ',
 '      ++rrrrrr++      ',
 '    ++rrrrrrrrrr++    ',
 '  ++rrrrrrrrrrrrrr++  ',
 ' ++++++++++++++++++++ ',
 ' ++rrrrrrrrrrrrrrrr++ ',
 ' +s+rr###rrr###rrr+s+ ',
 ' +s+rrrr#rrr#r#rrr+s+ ',
 '+sss+r###rrr#r#rr+sss+',
 '+sss+r#rrrrr#r#rr+sss+',
 '+ssss+###rrr###r+ssss+',
 '+ssss+rrrrrrrrrr+ssss+',
 '+ss++s+rrrrrrrr+s++ss+',
 '+++ssss+rrrrrr+ssss+++',
 ' ++sssss+rrrr+sssss++ ',
 '   ++sss+rrrr+sss++   ',
 '     ++ss+rr+ss++     ',
 '       ++s++s++       ',
 '         ++++         '
 )
 $colors=@{'+'='FFB276';'r'='B62443';'s'='731F39';'#'=$ivory}
 for($y=0;$y -lt $rows.Count;$y++){
  for($x=0;$x -lt 22;$x++){
   $c=$rows[$y].Substring($x,1)
   if($c -ne ' '){Paint-Box (5+$x) (6+$y) 1 1 $colors[$c]}
  }
 }
 $g.ResetTransform()
}
$bmp=[Drawing.Bitmap]::new(512,512)
$g=[Drawing.Graphics]::FromImage($bmp)
Draw-Emblem 0 0 16
$svg = @('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 32" shape-rendering="crispEdges">')
for($y=0;$y -lt 32;$y++){
 for($x=0;$x -lt 32;$x=$end){
  $pixel=$bmp.GetPixel(($x*16),($y*16))
  $end=$x+1
  while($end -lt 32 -and $bmp.GetPixel(($end*16),($y*16)) -eq $pixel){$end++}
  $svg += ('<rect x="{0}" y="{1}" width="{2}" height="1" fill="#{3}"/>' -f $x,$y,($end-$x),$pixel.Name.Substring(2))
 }
}
($svg + '</svg>') | Set-Content "$dir/roleplay-status.svg" -Encoding ascii
$bmp.Save("$dir/icon.png",[Drawing.Imaging.ImageFormat]::Png)
$bmp.Save("$out/roleplay-status.png",[Drawing.Imaging.ImageFormat]::Png)
$g.Dispose()
$bmp.Dispose()
Copy-Item "$dir/icon.png" "$dir/../../src/main/resources/assets/roleplay_status/icon.png" -Force
$bmp=[Drawing.Bitmap]::new(1800,600)
$g=[Drawing.Graphics]::FromImage($bmp)
Paint-Box 0 0 1800 600 $ink
Paint-Box 18 18 1764 564 $frame
Paint-Box 20 20 1760 560 $ink
Paint-Box 27 27 1746 546 '412933'
Paint-Box 29 29 1742 542 $ink
Draw-Emblem 447 55 4
Paint-Box 189 403 645 3 'D78664'
$g.SmoothingMode=[Drawing.Drawing2D.SmoothingMode]::AntiAlias
Set-Lettering 'Roleplay Status' 90 1 511 243 $ivory
Set-Lettering '& Essentials' 90 1 511 343 $ivory
Set-Lettering 'Character names, local chat and dice' 37 0 511 468 'E3BFA6'
Paint-Box 1015 40 746 521 'D78664'
Paint-Box 1019 44 738 513 '371F2C'
$g.SmoothingMode=[Drawing.Drawing2D.SmoothingMode]::None
$sheet=[Drawing.Bitmap]::new("$out/dice-shapes.png")
function Draw-Die($index,$cx,$cy,$scale){
 for($y=0;$y -lt 54;$y++){
  for($x=0;$x -lt 48;$x++){
   $pixel=$sheet.GetPixel(($index*144+$x*3),($y*3))
   $rgb=$pixel.Name.Substring(2)
   if($rgb -ne '17181d'){Paint-Box ($cx+($x-24)*$scale) ($cy+($y-30)*$scale) $scale $scale $rgb}
  }
 }
}
Draw-Die 5 1186 390 6
Draw-Die 2 1602 386 6
Draw-Die 6 1390 252 8
$sheet.Dispose()
$bmp.Save("$out/roleplay-status-banner.png",[Drawing.Imaging.ImageFormat]::Png)
$g.Dispose()
$bmp.Dispose()
foreach($key in @('modrinth','curseforge','guide','source','community')){
 $width=@{modrinth=126;curseforge=145;guide=97;source=108;community=144}[$key]
 $bmp=[Drawing.Bitmap]::new($width,30)
 $g=[Drawing.Graphics]::FromImage($bmp)
 Paint-Box 0 0 $width 30 $ink
 Paint-Box 0 0 30 30 $frame
 $glyph=@{
  modrinth=@('001111100','011000110','110111011','101100101','101011101','001010101','110111011','011000110','001111100')
  curseforge=@('111111111','011111111','001111110','000111100','000111000','001111100','011001110','110000111','000000000')
  guide=@('000000000','111101111','100111001','100010001','100010001','100010001','111010111','000111000','000000000')
  source=@('000000000','000001000','001001100','010010010','100010001','010010010','001100100','000100000','000000000')
  community=@('000000000','111111111','100000001','101010101','100000001','111101111','001110000','001100000','000000000')
 }[$key]
 for($i=0;$i -lt 9;$i++){
    for($j=0;$j -lt 9;$j++){
        if($glyph[$i][$j] -eq '1'){Paint-Box (6+2*$j) (6+2*$i) 2 2 $leaf}
    }
 }
 $g.SmoothingMode=[Drawing.Drawing2D.SmoothingMode]::AntiAlias
 Set-Lettering ($key.ToUpperInvariant()) 12 1 (($width+30)/2) 15 $ivory
 $bmp.Save("$out/$key.png",[Drawing.Imaging.ImageFormat]::Png)
 $g.Dispose()
 $bmp.Dispose()
}

# Keep the original Tab screenshots at native resolution.
$labels=@('Standard indicators','Out of Character','Open to RP')
$notes=@('Colors only','Colorblind mode with labels and a square outline','Colorblind mode with labels and a plus sign')
$shots=@('standard','colorblind-ooc','colorblind-open-rp') | ForEach-Object { [Drawing.Bitmap]::new("$out/tab-$_-original.png") }
$w=84+($shots|Measure-Object Width -Maximum).Maximum
$h=439+($shots|Measure-Object Height -Sum).Sum
$bmp=[Drawing.Bitmap]::new([int]$w,[int]$h)
$g=[Drawing.Graphics]::FromImage($bmp)
Paint-Box 0 0 $w $h $ink
$g.SmoothingMode=[Drawing.Drawing2D.SmoothingMode]::AntiAlias
Set-Lettering 'Tab indicators' 36 1 ($w/2) 58 $ivory
$y=108
for($i=0;$i -lt 3;$i++){
 $shot=$shots[$i]
 Paint-Box 18 $y ($w-36) ($shot.Height+90) '371F2C'
 Set-Lettering $labels[$i] 25 1 ($w/2) ($y+23) $ivory
 Set-Lettering $notes[$i] 19 0 ($w/2) ($y+51) $leaf
 $g.DrawImageUnscaled($shot,[int](($w-$shot.Width)/2),($y+72))
 $y+=$shot.Height+108
 $shot.Dispose()
}
$bmp.Save("$out/tab-accessibility-comparison.png",[Drawing.Imaging.ImageFormat]::Png)
$g.Dispose()
$bmp.Dispose()
@'
const sharp=require("sharp"), [out,dir,media]=process.argv.slice(2);
(async()=>{
 for (const name of ["roleplay-status","roleplay-status-banner","modrinth","curseforge","guide","source","community","tab-accessibility-comparison"]){
  const dest=name.startsWith("tab-")?media:dir;
  await sharp(out+"/"+name+".png").webp({lossless:true,effort:6}).toFile(dest+"/"+name+".webp");
 }
})();
'@ | node - $out $dir $media
if($LASTEXITCODE){ throw 'WebP export failed' }
Write-Output $out
