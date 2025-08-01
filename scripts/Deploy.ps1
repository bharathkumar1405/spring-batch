    [CmdletBinding()]
    Param (

        [Parameter(Mandatory = $true)]
        [String] $Drive,

        [Parameter(Mandatory = $true)]
        [String] $Path,

        [Parameter(Mandatory = $true)]
        [String] $Service,

        [Parameter(Mandatory = $true)]
        [String] $Artifact,

        [Parameter(ParameterSetName = 'Java')][switch]$CopyJava,
        [Parameter(ParameterSetName = 'Java', Mandatory = $false)][String]$JavaImageType = "jdk",
        [Parameter(ParameterSetName = 'Java', Mandatory = $false)][int]$JavaVersion = 17
    )

    $JavaDownloadLinkLookup = @{
        17 = 'https://aka.ms/download-jdk/microsoft-jdk-17-windows-x64.zip'
        11 = 'https://aka.ms/download-jdk/microsoft-jdk-11-windows-x64.zip'
    }

    $StartDate = Get-Date -Format "yyyyMMdd-HHmmss"
    $TranscriptName = "${StartDate}-${Service}-devops-transcript.txt"
    Start-Transcript -Path $HOME\DevOps\${TranscriptName}

    Write-Host "Execution Host - $( (Get-Host).Name )" -ForegroundColor Cyan

    $AppPath = "${Drive}:\${Path}"

    try
    {

        Write-Host "Save current progress preference and hide the progress" -ForegroundColor Cyan
        $PrevProgressPreference = $global:ProgressPreference
        $global:ProgressPreference = 'SilentlyContinue'

        $ServiceExists = Get-Service -Name $Service -ErrorAction SilentlyContinue
        if ($null -eq $ServiceExists)
        {
        }
        else
        {
            Write-Host "Stopping the service"
            Get-Service $Service | Where-Object { $_.Status -eq 'Running' } | Stop-Service

            Write-Host "Waiting for service to stop" -ForegroundColor Cyan
            (Get-Service $Service).WaitForStatus('Stopped', '00:02:00')
        }

        # Check if the process is still running.
        if ((Get-Process ${Service}*).Length -igt 0)
        {
            Write-Host "Killing ${Service}* processes, since it failed to stop." -ForegroundColor Yellow
            Get-Process ${Service}* | Stop-Process -Force
        }

        Write-Host "Creating back up" -ForegroundColor Cyan
        $BackupName = (Get-Date).ToString("yyyy-MM-dd-HH-mm")
        $BackupPath = "${Drive}:\_bkp\${BackupName}"

        New-Item -ItemType Directory -Force -Path $BackupPath

        if ($AppPath | Test-Path)
        {
            Move-Item -Path $AppPath -Destination $BackupPath
        }

        Write-Host "Creating new folder for the application" -ForegroundColor Cyan
        New-Item -ItemType Directory -Force -Path $AppPath

        if ($CopyJava.IsPresent)
        {

            Write-Host "Downloading JDK from the URL" -ForegroundColor Cyan

            # $JavaApiRes = Invoke-RestMethod "https://api.adoptium.net/v3/assets/latest/17/hotspot?architecture=x64&image_type=${JavaImageType}&os=windows&vendor=eclipse" -UseBasicParsing
            # $JavaUrl = $JavaApiRes[0].binary.package.link

            $JavaUrl = $JavaDownloadLinkLookup[$JavaVersion]

            Invoke-WebRequest -Uri "$JavaUrl" -OutFile "${PSScriptRoot}\${JavaImageType}.zip"

            # If download successfull
            if (Test-Path -Path "${JavaImageType}.zip")
            {
                Write-Host "Unziping the downloaded JDK" -ForegroundColor Cyan
                Expand-Archive -Path "${JavaImageType}.zip" -DestinationPath ${AppPath} -Force

                Write-Host "Renaming downloaded java image to just ${JavaImageType}" -ForegroundColor Cyan
                # The downloaded zip starts with jdk*
                Get-ChildItem -Path $AppPath -Filter 'jdk-*' -Directory -Depth 0 | Rename-Item -NewName ${JavaImageType}

                Write-Host "Renaming java.exe" -ForegroundColor Cyan
                Copy-Item "${AppPath}\${JavaImageType}\bin\java.exe" -Destination "${AppPath}\${JavaImageType}\bin\${Service}-java.exe" -Force
            }
            else
            {
                Write-Host "Failed to download java image" -Foreground Red
                Exit 1
            }
        }

        Write-Host "Unziping new application verison" -ForegroundColor Cyan
        Expand-Archive $Artifact -DestinationPath ${AppPath} -Force

        if ($null -eq $ServiceExists)
        {
            Write-Host "Service doesn't exists, installing it" -ForegroundColor Cyan
            & ${AppPath}\bin\${Service}.exe install | out-null
        }

        Write-Host "Removing password from the config file." -ForegroundColor Cyan
        (Get-Content ${AppPath}\bin\${Service}.xml) -Replace '<password>.*<\/password>', '<!--<password>**removed**</password>-->' | Set-Content ${AppPath}\bin\${Service}.xml

        Write-Host "Checking if Service install was successfull"
        $ServiceExists = Get-Service -Name $Service -ErrorAction SilentlyContinue
        if ($null -eq $ServiceExists)
        {
            Write-Host "Service installation failed" -ForegroundColor Red
            Exit 1
        }
        else
        {
            Write-Host "Service installation was successful. Starting the service" -ForegroundColor Cyan
            Start-Service $Service

            Write-Host "Waiting for service to start" -ForegroundColor Cyan
            (Get-Service $Service).WaitForStatus('Running', '00:02:00')
        }

        Write-Host "Restoring the original behavior for PS Progress" -ForegroundColor Cyan
        $global:ProgressPreference = $PrevProgressPreference

        Write-Host "Installation successfull" -ForegroundColor Green
        Exit 0
    }
    catch
    {
        Write-Host $( $_ | Out-String ) -ForegroundColor Red
        Exit 1
    }
    finally
    {
        Stop-Transcript
    }