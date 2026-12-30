@echo off
setlocal EnableDelayedExpansion
set "MODE=enable"
set "USER_ID=0"
if /i "%~1"=="default" set "MODE=default-state"
if /i "%~1"=="d" set "MODE=default-state"
if /i "%~1"=="enable" set "MODE=enable"
if /i "%~1"=="e" set "MODE=enable"
set "LIST=%TEMP%\reparation-components.txt"
set "BACKUP=packages-before-%RANDOM%.txt"
set "LOG=restore-%RANDOM%.log"

adb devices | find "device" >nul
if errorlevel 1 (
  echo No authorized Android device found.
  exit /b 1
)
adb shell su -c "id" | find "uid=0" >nul
if errorlevel 1 (
  echo Root is unavailable. Authorize su and try again.
  exit /b 1
)

> "%LIST%" (
echo ai.mistral.chat/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo ai.mistral.chat/expo.modules.notifications.service.NotificationsService
echo ai.perplexity.app.android/ai.perplexity.app.android.assistant.action.reminders.ReminderBootCompletedReceiver
echo ai.perplexity.app.android/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo am.radiogr/am.radiogr.broadcast_receivers.BootReceiver
echo am.radiogr/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo anddea.youtube/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo anddea.youtube/com.google.android.libraries.youtube.mdx.background.MdxBackgroundScanBootReceiver
echo anddea.youtube/com.google.android.libraries.youtube.mdx.notification.continueontv.ContinueWatchingOnTvNotificationBroadcastReceiver
echo anddea.youtube/com.google.android.libraries.youtube.upload.service.UploadsBootReceiver
echo app.morphe.android.apps.youtube.music/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo app.morphe.manager/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo app.nectarlink/app.nectarlink.android.service.StartupReceiver
echo app.rvx.android.youtube/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo app.rvx.android.youtube/com.google.android.libraries.notifications.platform.entrypoints.restart.RestartReceiver
echo app.rvx.android.youtube/com.google.android.libraries.youtube.mdx.background.MdxBackgroundScanBootReceiver
echo app.rvx.android.youtube/com.google.android.libraries.youtube.mdx.notification.continueontv.ContinueWatchingOnTvNotificationBroadcastReceiver
echo app.rvx.android.youtube/com.google.android.libraries.youtube.upload.service.UploadsBootReceiver
echo ar.com.thinkmobile.ezturnscast/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo ch.protonvpn.android/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo ch.protonvpn.android/com.protonvpn.android.vpn.autoconnect.AutoConnectBootReceiver
echo com.Relmtech.Remote/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.alpha.lte4g/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.amazon.dee.app/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.amazon.dee.app/com.amazon.alexa.alertsca.AlertReschedulingBootCompletedReceiver
echo com.amazon.dee.app/com.amazon.alexa.location.RebootBroadcastReceiver
echo com.amazon.dee.app/com.amazon.alexa.presence.service.receivers.PresenceForegroundServiceReceiver
echo com.amazon.dee.app/com.amazon.alexa.voice.handsfree.initialization.receivers.InitializationBootCompleteReceiver
echo com.amazon.dee.app/com.amazon.alexa.voice.handsfree.metrics.permission.PermissionCheckReceiver
echo com.amazon.dee.app/com.amazon.alexa.wakeword.speakerverification.model.SpeakerVerificationModelDownloadReceiver
echo com.amazon.dee.app/com.amazon.deecomms.remoteConfig.ConfigurationSyncReceiver
echo com.anthropic.claude/com.anthropic.claude.madewidget.appwidget.TilesAtRestart
echo com.apkmirror.helper.prod/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.appdesign.formulairedz/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.appslab.nothing.widgetspro/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.appslab.nothing.widgetspro/com.appslab.nothing.widgetspro.services.BootReceiver
echo com.appslab.nothing.widgetspro/com.appslab.nothing.widgetspro.services.ScreenStateReceiver
echo com.appslab.nothing.widgetspro/com.onesignal.notifications.receivers.BootUpReceiver
echo com.arjanvlek.oxygenupdater/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.arjanvlek.oxygenupdater/com.oxygenupdater.receivers.DeviceBootOrAppUpdateReceiver
echo com.asrumon.telephoto/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.asrumon.telephoto/com.pravera.flutter_foreground_task.service.RebootReceiver
echo com.asrumon.telephoto/dev.fluttercommunity.plus.androidalarmmanager.RebootBroadcastReceiver
echo com.aurora.store/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.autonavi.minimap/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.b_lam.resplash/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.canva.editor/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.cdev.spotify_downloader/me.carda.awesome_notifications.DartRefreshSchedulesReceiver
echo com.dealabs.apps.android/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.dealabs.apps.android/com.pepper.apps.android.content.broadcastreceiver.DeviceBootBroadcastReceiver
echo com.deku.watcher/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.discord/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.doros4u.EmployerDz/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.facebook.katana/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.facebook.katana/com.facebook.account.login.notification.LoginNotificationServiceScheduler
echo com.facebook.katana/com.facebook.battery.monitor.ContinuousBatteryMonitorService$BroadcastReceiver
echo com.facebook.katana/com.facebook.errorreporting.lacrima.detector.broadcast.SecureShutdownBootBroadcastReceiver
echo com.facebook.katana/com.facebook.notifications.recovery.replay.NotifRecoveryReceiver
echo com.facebook.katana/com.facebook.push.mqtt.receiver.BootCompleteBroadcastReceiver
echo com.facebook.katana/com.facebook.rti.orca.UpdateQeBroadcastReceiver
echo com.fluffy3d.iconpack/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.frandroid.app/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.frandroid.app/com.onesignal.notifications.receivers.BootUpReceiver
echo com.gameloft.android.ANMP.GloftA8HM/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.gameloft.android.ANMP.GloftA8HM/com.gameloft.android.ANMP.GloftA8HM.BootCompletedReceiver
echo com.gameloft.android.ANMP.GloftA8HM/com.gameloft.android.ANMP.GloftA8HM.PushNotification.LocalPushReceiver
echo com.genraltvpro.app/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.gianlu.aria2app/com.gianlu.aria2app.services.BootCompletedReceiver
echo com.google.android.apps.docs/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.google.android.apps.docs/com.google.android.apps.docs.drive.androiddesktop.EntrypointConfigurationBroadcastReceiver
echo com.google.android.apps.docs/com.google.android.libraries.notifications.platform.entrypoints.restart.RestartReceiver
echo com.google.android.keep/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.google.android.keep/com.google.android.apps.keep.shared.serviceenabler.EnablerBroadcastReceiver
echo com.google.android.keep/com.google.android.libraries.notifications.platform.entrypoints.restart.RestartReceiver
echo com.google.android.safetycore/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.google.android.verifier/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.google.android.verifier/com.google.android.verifier.helpers.work.impl.standard.WorkBroadcastReceiver
echo com.heytap.music/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.heytap.pictorial/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.heytap.pictorial/com.heytap.pictorial.receiver.BootCompletedReceiver
echo com.huawei.maps.app/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.hztscctv.google.android/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.incibeauty/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.infomaniak.swisstransfer/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.ismartcoding.plain/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.ivor.ivormusic/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.j.m3play/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.jndapp.anime.depth.live.wallpaper/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.jndapp.anime.depth.live.wallpaper/com.onesignal.notifications.receivers.BootUpReceiver
echo com.jndapp.depth.live.wallpaper/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.jndapp.depth.live.wallpaper/com.onesignal.notifications.receivers.BootUpReceiver
echo com.jndapp.nothing.widgets.pack/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.receivers.BootCompletedReceiver
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.receivers.BootReceiver
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.BatteryWidget1
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.BatteryWidget5
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.BatteryWidget6
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.BatteryWidget7
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.BatteryWidget8
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.CalendarWidget1
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.CalendarWidget3
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.CalendarWidget5
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.ClockWidget1
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.ClockWidget11
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.ClockWidget16
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.ClockWidget17
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.ClockWidget18
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.ClockWidget19
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.ClockWidget2
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.ClockWidget3
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.ClockWidget4
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.HybridClock1
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.NotesWidget1
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.NotesWidget2
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.OneContactTelegram
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.OneContactWhatsapp
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WeatherWidget3
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAgeCounter
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAnalogClock1
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAnalogClock11
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAnalogClock2
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAnalogClock3
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAnalogClock4
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAnalogClock5
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAnalogClock6
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAnalogClock7
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAnalogClock8
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAnalogClock9
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAppFolder1
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAppFolder2
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAppLauncher1
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetAppLauncher2
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetCalc
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetContact1
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetContact2
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetContact3
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetContact4
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetContact5
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetContact6
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetCustomQuote
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetGameFlipACoin
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetGameTruthDare
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetGoogle4
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetGoogle5
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetGoogle6
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetOtherDeviceName
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetOtherIP
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetOtherLastBoot
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetOtherOS
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetOtherStorage
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetOtherStorageRemain
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetPedometer
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetQuote1
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetQuote2
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetSettingsDND
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetSettingsDND2
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetText1
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetText2
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetToDo
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetToDo2
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetWeatherMoonphase
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetWeatherMoonphase2
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetWeatherSunSetRise
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetWeatherSunSetRise2
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.WidgetWeatherWind
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.digital.ClockWidget12
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.digital.ClockWidget13
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.digital.ClockWidget14
echo com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.widgets.digital.ClockWidget15
echo com.jndapp.nothing.widgets.pack/com.onesignal.notifications.receivers.BootUpReceiver
echo com.kanout.mawaqit/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.kanout.mawaqit/com.kanout.mawaqit.provider.receiver.AlarmBroadcastReceiver
echo com.kanout.mawaqit/com.kanout.mawaqit.provider.receiver.PrayerAlarmReceiver
echo com.kanout.mawaqit/dev.fluttercommunity.plus.androidalarmmanager.RebootBroadcastReceiver
echo com.lagradost.cloudstream3/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.ledremote.led_remote/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.lstapps.musicwidgetandroid12/com.lstapps.musicwidgetandroid12.service.BootReceiver
echo com.magiconnect.tcast/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.microsoft.office.officehubrow/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.microsoft.office.officehubrow/com.microsoft.office.BackgroundTaskHost.SystemBroadcastReceiver
echo com.mtv.sai/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.myfitnesspal.android/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.myfitnesspal.android/com.myfitnesspal.service.notifications.local.LocalNotificationReceiver
echo com.myinsta.android/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.myinsta.android/com.facebook.errorreporting.lacrima.detector.broadcast.SecureShutdownBootBroadcastReceiver
echo com.myinsta.android/com.instagram.api.realtimepeak.LauncherSyncBootReceiver
echo com.myinsta.android/com.instagram.notifications.local.LocalNotificationBootReceiver
echo com.myinsta.android/com.instagram.push.FbnsInitBroadcastReceiver
echo com.myinsta.android/com.instagram.push.RefreshPushTokenBootReceiver
echo com.nearme.gamecenter/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.nearme.gamecenter/com.heytap.cdo.client.receiver.BootReceiver
echo com.nichind.comine/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.nichind.comine/app.tauri.notification.LocalNotificationRestoreReceiver
echo com.oneplus.backuprestore/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.oneplus.brickmode/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.oneplus.brickmode/com.oneplus.brickmode.receiver.BreathCheckReceiver
echo com.oneplus.mall/com.heytap.login.receiver.LoginStatusReceiver
echo com.oneplus.mall/com.oneplus.membership.sdk.login.LoginStatusReceiver
echo com.oneplus.note/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.oneplus.note/com.nearme.note.util.AlarmUtils$AlarmReceiver
echo com.oplus.riderMode/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.pockethost/com.pockethost.service.BootReceiver
echo com.psiphon3.subscription/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.re.mibandmaps/com.re.mibandmaps.BootReceiver
echo com.rhmsoft.edit/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.riad.ee/com.webtoapp.core.autostart.BootReceiver
echo com.shazam.android/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.shazam.android/com.shazam.android.receiver.BootReceiver
echo com.simonedev.wpv/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.skeler.scanely/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.spotify.music/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.spotify.music/com.spotify.visualdifferentiation.timebaseddynamicappiconimpl.TimeBasedDynamicAppIconUpdateReceiver
echo com.stash.app/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.stash.app/com.stash.core.data.sync.BootReceiver
echo com.suvojeet.suvmusic/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.teslacoilsw.launcher/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.w2a.be52/com.webtoapp.core.autostart.BootReceiver
echo com.w2a.fiwa/com.webtoapp.core.autostart.BootReceiver
echo com.w2a.t7km/com.webtoapp.core.autostart.BootReceiver
echo com.wadiget/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.wadiget/com.wadiget.widget.MidnightReceiver
echo com.wallpaperscraft.wallpaper/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.wallpaperscraft.wallpaper/com.wallpaperscraft.wallpaper.lib.BootReceiver
echo com.waypoint.app/com.waypoint.app.QuestAlarmReceiver
echo com.webtoapp/com.webtoapp.core.autostart.BootReceiver
echo com.xsquarestudio.forcelte/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.xsquarestudio.forcelte/com.cumberland.sdk.core.broadcast.receiver.BootReceiver
echo com.ysxlite.cam/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.zhiliaoapp.musically/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo com.zhiliaoapp.musically/com.tiktok.plugin.client.streak.BootReceiver
echo dev.davidv.translator/dev.davidv.translator.TapToTranslateBootReceiver
echo dev.rokitskiy.gtr2_watchface/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo dev.rokitskiy.gtr2_watchface/com.startapp.sdk.adsbase.remoteconfig.BootCompleteListener
echo dz.radioalgerie.algerian_radio/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo flar2.devcheck/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo flar2.devcheck/flar2.devcheck.batteryMonitor2.sampling.BatteryMonitor2BootReceiver
echo flar2.devcheck/flar2.devcheck.utils.BootReceiver
echo fr.playsoft.teleloisirs/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo fr.playsoft.teleloisirs/teleloisirs.leanback.ui.receiver.OnBootCompleted
echo fr.playsoft.teleloisirs/teleloisirs.section.lottery.receiver.LotteryBootReceiver
echo fr.playsoft.teleloisirs/teleloisirs.ui.other.receiver.ReceiverBootComplete
echo geektech.technewsapp/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo invoice.invoicemaker.estimatemaker.billingapp/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo io.github.wifi_password_manager/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo moe.shizuku.privileged.api/moe.shizuku.manager.receiver.BootCompleteReceiver
echo net.oneplus.forums/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo net.xblacky.wallx/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo network.loki.messenger/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo network.loki.messenger/org.thoughtcrime.securesms.notifications.BackgroundPollManager$BootBroadcastReceiver
echo network.loki.messenger/org.thoughtcrime.securesms.service.BootReceiver
echo network.loki.messenger/org.thoughtcrime.securesms.service.PersistentConnectionBootListener
echo org.drive_hunter/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo org.kde.kdeconnect_tp/org.kde.kdeconnect.KdeConnectBroadcastReceiver
echo org.localsend.localsend_app/com.pravera.flutter_foreground_task.service.RebootReceiver
echo photoeditor.photoretouch.removeobjects.retouch/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo qrcodegenerator.qrcreator.qrmaker.createqrcode.pro/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo qrcodegenerator.qrcreator.qrmaker.createqrcode/androidx.work.impl.background.systemalarm.RescheduleReceiver
echo uz.unnarsx.cherrygram/org.telegram.messenger.AppStartReceiver
)
for /f "tokens=*" %%A in ('find /c /v "" "%LIST%"') do set "COUNT=%%A"

echo Creating backup: %BACKUP%
adb shell su -c "dumpsys package" > "%BACKUP%" 2>&1
if errorlevel 1 (
  echo Backup failed. No component was changed.
  del "%LIST%" >nul 2>&1
  exit /b 1
)

echo.
echo Mode: %MODE%
echo User: %USER_ID%
echo Components: %COUNT%
echo Backup: %BACKUP%
choice /c ON /m "Continue? [O=Oui, N=Non]"
if errorlevel 2 goto :cancel
goto :confirmed

:cancel
echo Cancelled. No component was changed.
del "%LIST%" >nul 2>&1
exit /b 0

:confirmed
set "SUCCESS=0"
set "FAILED=0"
for /f "delims=" %%C in ('type "%LIST%"') do (
  echo [!SUCCESS!/%COUNT!] !MODE! %%C
  adb shell su -c "pm !MODE! --user !USER_ID! '%%C'" >> "%LOG%" 2>&1
  if errorlevel 1 (
    set /a "FAILED+=1"
  ) else (
    set /a "SUCCESS+=1"
  )
)
echo.
echo Succeeded: !SUCCESS!
echo Failed: !FAILED!
echo Backup: %BACKUP%
echo Log: %LOG%
del "%LIST%" >nul 2>&1
if !FAILED! GTR 0 exit /b 1
exit /b 0
