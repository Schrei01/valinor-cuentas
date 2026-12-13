$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$sdk="$env:LOCALAPPDATA\Android\Sdk"
$bt="$sdk\build-tools\36.0.0"
$lib="$sdk\platforms\android-36\android.jar"
$env:JAVA_HOME = (Get-Item 'C:\Program Files\Java\jdk-21*' | Select-Object -First 1).FullName
$env:Path="$env:JAVA_HOME\bin;$env:Path"
function Invoke-BuildStep {
  $program,$parameters=$args
  & $program @parameters
  if($LASTEXITCODE){throw "Failed $program"}
}
New-Item -Force -ItemType Directory out/classes,out/dex | Out-Null
Invoke-BuildStep "$bt\aapt2.exe" compile --dir res -o out/res.zip
Invoke-BuildStep "$bt\aapt2.exe" link -I $lib -A assets --java out --manifest AndroidManifest.xml -o out/base.apk out/res.zip
Invoke-BuildStep javac -encoding UTF-8 --release 8 -classpath $lib -d out/classes Main.java Billing.java Startup.java Diagnostics.java out/co/valinor/cuentas/R.java
Invoke-BuildStep jar cf out/code.jar -C out/classes .
Invoke-BuildStep "$bt\d8.bat" --lib $lib --min-api 26 --output out/dex out/code.jar
Invoke-BuildStep jar uf out/base.apk -C out/dex classes.dex
Invoke-BuildStep "$bt\zipalign.exe" -f 4 out/base.apk out/aligned.apk
$key="$env:USERPROFILE\.android\valinor.p12"
$secret="$key.secret"
if(!(Test-Path $key)){
  $env:VALINOR_PASS=[guid]::NewGuid().ToString('N')
  ConvertTo-SecureString $env:VALINOR_PASS -AsPlainText -Force | ConvertFrom-SecureString | Set-Content $secret
  Invoke-BuildStep keytool -genkeypair -alias valinor -keyalg RSA -keysize 3072 -validity 10000 -keystore $key '-storepass:env' VALINOR_PASS -dname 'CN=Valinor'
}
$env:VALINOR_PASS=[System.Net.NetworkCredential]::new('',(Get-Content $secret | ConvertTo-SecureString)).Password
Invoke-BuildStep "$bt\apksigner.bat" sign --ks $key --ks-pass env:VALINOR_PASS --v4-signing-enabled false --out ../Valinor.apk out/aligned.apk
Remove-Item Env:VALINOR_PASS
Invoke-BuildStep "$bt\apksigner.bat" verify --verbose ../Valinor.apk
