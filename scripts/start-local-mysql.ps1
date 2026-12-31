$ErrorActionPreference = 'Stop'

if (-not $env:DB_USERNAME -or -not $env:DB_PASSWORD) {
    $env:DB_USERNAME = [Environment]::GetEnvironmentVariable('DB_USERNAME', 'User')
    $env:DB_PASSWORD = [Environment]::GetEnvironmentVariable('DB_PASSWORD', 'User')
}
if (-not $env:DB_USERNAME -or -not $env:DB_PASSWORD) {
    throw 'Set the current-user DB_USERNAME and DB_PASSWORD environment variables first.'
}

$mysqlRoot = Join-Path $env:LOCALAPPDATA 'Programs\MySQL\mysql-8.4.13.1\mysql-8.4.13.1-winx64'
$mysqld = Join-Path $mysqlRoot 'bin\mysqld.exe'
$mysqladmin = Join-Path $mysqlRoot 'bin\mysqladmin.exe'
$dataDir = Join-Path $env:LOCALAPPDATA 'Programs\MySQL\data'
if (-not (Test-Path -LiteralPath $mysqld)) {
    throw "User-local MySQL was not found at $mysqlRoot. Install MySQL 8.4 first."
}

$env:MYSQL_PWD = $env:DB_PASSWORD
try {
    $ping = & $mysqladmin --protocol=tcp --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME ping 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Output 'MySQL is already accepting local connections on 127.0.0.1:3306.'
        exit 0
    }

    $args = @('--no-defaults', "--basedir=$mysqlRoot", "--datadir=$dataDir", '--port=3306', '--bind-address=127.0.0.1', '--mysqlx=0')
    Start-Process -FilePath $mysqld -ArgumentList $args -WindowStyle Hidden | Out-Null
    for ($attempt = 0; $attempt -lt 30; $attempt++) {
        Start-Sleep -Seconds 1
        & $mysqladmin --protocol=tcp --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME ping 2>$null | Out-Null
        if ($LASTEXITCODE -eq 0) {
            Write-Output 'MySQL is ready on 127.0.0.1:3306.'
            exit 0
        }
    }
    throw 'MySQL did not become ready within 30 seconds. Check the MySQL data directory and port 3306.'
}
finally {
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
}
