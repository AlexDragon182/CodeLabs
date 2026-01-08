package com.example.codelabs.codelabs
import kotlin.system.*
import kotlinx.coroutines.*


object IntroALasCorrutinas {
    fun main() {
        val time = measureTimeMillis { // for measurint the time of code in milis
            runBlocking {//for allowing the corroutines
                println("Weather forecast")
                launch { // para ejecucion de manera asincrona al mismo tiempo
                    printForecast()
                }
                launch { // se reduce el tiempo
                    printTemperature()
                }
                println("Have a good day!")
            }
        }
        println("Execution time: ${time / 1000.0} seconds")
    }
    suspend fun printForecast() {//suspend makes a function a corroutine
        delay(1000)
        println("Sunny")
    }

    suspend fun printTemperature() {
        delay(1000)
        println("30\u00b0C")
    }



    fun main2() {
        runBlocking {
            println("Weather forecast")
            val forecast: Deferred<String> = async { //un objeto deffered se hace con la promesa de que estara ahi
                getForecast()
            }
            val temperature: Deferred<String> = async {
                getTemperature()
            }
            println("${forecast.await()} ${temperature.await()}") // await es para esperar ese mismo resultado
            println("Have a good day!")
        }
    }suspend fun getForecast(): String {
        delay(1000)
        return "Sunny"
    }

    suspend fun getTemperature(): String {
        delay(1000)
        return "30\u00b0C"
    }

    //Descomposicion paralela


    fun main3() {
        runBlocking {
            println("Weather forecast")
            println(getWeatherReport())
            println("Have a good day!")
        }
    }

    //Con coroutineScope(), si bien la función realiza, de forma interna, la tarea en simultáneo, al llamador le aparece como una operación síncrona porque coroutineScope no se mostrará hasta que se complete toda la tarea.
    suspend fun getWeatherReport() = coroutineScope { //solo se mostrará una vez que se haya completado toda la tarea, incluidas las corrutinas que haya iniciado.
        val forecast = async { getForecast2() }
        val temperature = async { getTemperature2() } //async es para que el codigo de ejecute de manera asincrona
        "${forecast.await()} ${temperature.await()}" // await se asegura que ambos resultados esten para mostrarse
    }

    suspend fun getForecast2(): String {
        delay(1000)
        return "Sunny"
    }

    suspend fun getTemperature2(): String {
        delay(1000)
        return "30\u00b0C"
    }

    //Escepciones y cancelacion
    fun main4() {
        runBlocking {
            println("Weather forecast")
            try {
                println(getWeatherReport4())
            } catch (e: AssertionError) {
                println("Caught exception in runBlocking(): $e")
                println("Report unavailable at this time")
            }
            println("Have a good day!")
        }
    }

    suspend fun getWeatherReport4() = coroutineScope {
        val forecast = async { getForecast4() }
        val temperature = async {//async productor
            try {// por si una llega y la otra no , try y catch pueden atrapar estos errores.
                getTemperature()
            } catch (e: AssertionError) {
                println("Caught exception $e")
                "{ No temperature found }"
            }
        }
        "${forecast.await()} ${temperature.await()}"//await consumidor
    }

    suspend fun getForecast4(): String {
        delay(1000)
        return "Sunny"
    }

    suspend fun getTemperature4(): String {
        delay(500)
        throw AssertionError("Temperature is invalid")
        return "30\u00b0C"
    }

    fun main5() {
        runBlocking {
            println("Weather forecast")
            println(getWeatherReport())
            println("Have a good day!")
        }
    }

    suspend fun getWeatherReport5() = coroutineScope { // alcance nuevo
        val forecast = async { getForecast5() }
        val temperature = async { getTemperature5() }

        delay(200)
        temperature.cancel() // se puede cancelar una corrutina y esto no afectara a otras corrutinas del mismo alcance y no se cancelara la superior

        "${forecast.await()}"
    }

    suspend fun getForecast5(): String {
        delay(1000)
        return "Sunny"
    }

    suspend fun getTemperature5(): String {
        delay(1000)
        return "30\u00b0C"
    }

    //Cuando inicias una corrutina con la función launch(), se muestra una instancia de Job. Dicha instancia contiene un controlador o referencia de la corrutina para que puedas administrar su ciclo de vida

    //val job = launch { ... }
    //job.cancel() //Si se cancela un trabajo superior, también se cancelan sus trabajos secundarios.

    //Nombre: Es el nombre de la corrutina para identificarla de forma única.
    //Trabajo: Controla el ciclo de vida de la corrutina.
    //Despachador: Envía la tarea al subproceso correspondiente.
    //Controlador de excepciones: Maneja las excepciones que arroja el código ejecutado en la corrutina.

    //Cada uno de los elementos en un contexto se puede agregar junto con el operador +. Por ejemplo, un CoroutineContext podría definirse de la siguiente manera:

    //Job() + Dispatchers.Main + exceptionHandler

    //scope.launch(Dispatchers.Default) {
        //...
    //}

    //Dispatchers.Main: Utiliza este despachador para ejecutar una corrutina en el subproceso principal de Android. Este despachador se usa principalmente para manejar interacciones y actualizaciones de la IU, así como realizar tareas rápidas.
    //Dispatchers.IO: Este despachador está optimizado para realizar E/S de disco o red fuera del subproceso principal. Por ejemplo, leer archivos o escribir en estos, y ejecutar cualquier operación de red.
    //Dispatchers.Default: Es un despachador predeterminado que se usa al llamar a launch() y async(), cuando no se especifica un despachador en su contexto. Puedes usar este despachador para realizar tareas intensivas a nivel computacional fuera del subproceso principal. Por ejemplo, el procesamiento de un archivo de imagen de mapa de bits.


    fun main6() {
        runBlocking {
            println("${Thread.currentThread().name} - runBlocking function")
            launch {
                println("${Thread.currentThread().name} - launch function")
                withContext(Dispatchers.Default) {
                    println("${Thread.currentThread().name} - withContext function")
                    delay(1000)
                    println("10 results found.")
                }
                println("${Thread.currentThread().name} - end of launch function")
            }
            println("Loading...")
        }
    }
}