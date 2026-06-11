package net.the_okazakis.eyedroptimer2

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.WindowManager
import android.widget.*


class MainActivity : AppCompatActivity() {



    lateinit var soundPool: SoundPool  //SoundPool
    private var sndstr = 0   //タイマースタート
    private var sndstr1 = 0  //1分タイマースタート
    private var sndstr5 = 0  //5分タイマースタート
    private var sndtime_up = 0  //時間です
    private var sndtimer_stop = 0  //タイマーストップ


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        //画面を消さない
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val chronometer: Chronometer = findViewById(R.id.chronometer )   //クロノメーター
        val start: ImageButton  = findViewById(R.id.start)               // スタートボタン
        val stop: ImageButton  = findViewById(R.id.stop)                 //ストップボタン
        val hun1: ImageButton = findViewById(R.id.hun1)                  //1分スタートボタン
        val hun5: ImageButton = findViewById(R.id.hun5)                  //5分スタートボタン

        val txv: TextView = findViewById(R.id.textView2)                 //テキスト
        val hun: EditText = findViewById(R.id.hun)  // 分
        val byo: EditText = findViewById(R.id.byo)  //秒


        var nhun : Int = hun.text.toString().toIntOrNull()?: 0
        var nbyo : Int = byo.text.toString().toIntOrNull()?: 0

        var times: Int = -1
        var limbyo:Int  = nhun.toInt() * 60 + nbyo.toInt()     //カウントする秒数

        //バイブレーター
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
       //0　開始までの待ち時間　100　振動時間　休止時間　・・・・・・　
        val tatchipattern = longArrayOf(0,100,200,100,200,100)   //待たずに開始　100ミリ秒振動　200ミリ秒停止　100ミリ秒振動　200ミリ秒停止　100ミリ秒振動
        val tatchipattern1 = longArrayOf(0,400,200,100)   //待たずに開始　100ミリ秒振動　200ミリ秒停止　100ミリ秒振動　200ミリ秒停止　100ミリ秒振動
        val tatchipattern5= longArrayOf(0,400,200,100,200,100,200,100,200,100,200,100)   //待たずに開始　100ミリ秒振動　200ミリ秒停止　100ミリ秒振動　200ミリ秒停止　100ミリ秒振動
        val stoppattern = longArrayOf(0,500,200,500,200,500,200,500)


        val tatchivib = VibrationEffect.createWaveform(tatchipattern, -1)  //　スタートボタンのバイブ　-1繰り返さない　0繰り返す（停止しない）　vibrator.cancel()　で
        val tatchivib1 = VibrationEffect.createWaveform(tatchipattern1, -1)  //1分本のバイブ　　　-1繰り返さない　0繰り返す（停止しない）　vibrator.cancel()　で
        val tatchivib5 = VibrationEffect.createWaveform(tatchipattern5, -1)  //5分ボタンのバイブ　　　-1繰り返さない　0繰り返す（停止しない）　vibrator.cancel()　で

        val stopvib = VibrationEffect.createWaveform(stoppattern, -1)    //ストップボタンのバイブ

        //soundPoolのAudioAttributes設定用パラレメーター
        val aa0 = AudioAttributes
            .Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

        soundPool = SoundPool.Builder().setAudioAttributes(aa0).setMaxStreams(3).build()
        sndstr = soundPool.load(this, R.raw.start, 1)   //タイマースタート
        sndstr1 = soundPool.load(this, R.raw.start1, 1)  //1分タイマースタート
        sndstr5 = soundPool.load(this, R.raw.start5, 1)  //5分タイマースタート
        sndtime_up = soundPool.load(this, R.raw.time_up, 1)  //時間です
        sndtimer_stop = soundPool.load(this, R.raw.timer_stop, 1)  //タイマーストップ


        //サウンドのon off
        var sound_flag  = 2   // 2:sound off  1: sound on

        val iv1: ImageView = findViewById(R.id.iv_vol)
        iv1.setImageResource(R.drawable.sound_off)


        stop.isEnabled = false


        // スタートブタンクリック
        fun startb(): Unit{
            start.setOnClickListener {
                start.isEnabled = false
                stop.isEnabled = true
                hun1.isEnabled = false
                hun5.isEnabled = false

                //vibrator.vibrate(500)
                vibrator.vibrate(tatchivib)

                nhun = hun.text.toString().toIntOrNull()?: 0
                nbyo = byo.text.toString().toIntOrNull()?: 0
                limbyo = nhun * 60 + nbyo

                txv.text = ""
                times = -1
                chronometer.base = SystemClock.elapsedRealtime()

                if(nbyo > 59){
                    txv.text = "秒は59以下を入力"
                    //byo.getEditableText().clear()
                    byo.setText("00")
                }
                else {

                    if(sound_flag == 1) {
                    soundPool.play(sndstr, 1.0f, 1.0f, 0, 0, 1.0f)
                    }
                    chronometer.start()
                }
            }
        }

        //ストップボタンクリック
        fun stopb ():Unit {
            stop.setOnClickListener {
                start.isEnabled = true
                stop.isEnabled = false
                hun1.isEnabled = true
                hun5.isEnabled = true

                vibrator.vibrate(tatchivib)

                if(sound_flag == 1) {
                soundPool.play(sndtimer_stop, 1.0f, 1.0f, 0, 0, 1.0f)
                }

                chronometer.stop()
                nhun = 0
                nbyo = 0
                limbyo = 0
                times = -1

            }
        }

        fun chrono ():Unit {
            //クロノメーター秒
            chronometer.setOnChronometerTickListener {
                times++

                if (times >= limbyo + 1) {
                    times = 0
                    limbyo = 0
                    txv.text = "終わり"
                    start.isEnabled = true
                    stop.isEnabled = false
                    hun1.isEnabled = true
                    hun5.isEnabled = true

                    //バイブレーター
                    vibrator.vibrate(stopvib)
                    if(sound_flag == 1) {
                    soundPool.play(sndtime_up, 1.0f, 1.0f, 0, 0, 1.0f)
                    }

                    chronometer.stop()
                }
            }
        }


        //1分タイマー
        fun timer1():Unit {
            hun1.setOnClickListener {
                start.isEnabled = false
                stop.isEnabled = true
                hun1.isEnabled = false
                hun5.isEnabled = false

                vibrator.vibrate(tatchivib1)

                limbyo = 60
                hun.setText("01")
                byo.setText("00")
                txv.text = ""
                times = -1
                chronometer.base = SystemClock.elapsedRealtime()

                if(sound_flag == 1) {
                soundPool.play(sndstr1, 1.0f, 1.0f, 0, 0, 1.0f)
                }

                chronometer.start()
            }
        }


        //5分タイマー
        fun timer5():Unit {
            hun5.setOnClickListener {
                start.isEnabled = false
                stop.isEnabled = true
                hun1.isEnabled = false
                hun5.isEnabled = false

                vibrator.vibrate(tatchivib5)

                limbyo = 300
                hun.setText("05")
                byo.setText("00")
                txv.text = ""
                times = -1
                chronometer.base = SystemClock.elapsedRealtime()

                if(sound_flag == 1) {
                soundPool.play(sndstr5, 1.0f, 1.0f, 0, 0, 1.0f)
                }


                chronometer.start()
            }
        }

        //サウンドのon off　フラグ
        fun on_off() {
            iv1.setOnClickListener {
                if (sound_flag == 2) {
                    iv1.setImageResource(R.drawable.sound_on)
                    sound_flag = 1

                } else {
                    iv1.setImageResource(R.drawable.sound_off)
                    sound_flag = 2
                }
            }
        }


        startb()
        stopb ()
        chrono ()
        timer1()
        timer5()
        on_off()
    }

}
