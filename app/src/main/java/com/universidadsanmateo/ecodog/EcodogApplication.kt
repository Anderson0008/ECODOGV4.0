package com.universidadsanmateo.ecodog

import android.app.Application
import com.universidadsanmateo.ecodog.data.Repositorio
import com.universidadsanmateo.ecodog.data.local.EcodogDatabase
import com.universidadsanmateo.ecodog.observer.NotificacionObserver
import com.universidadsanmateo.ecodog.observer.SeguimientoSimulado
import com.universidadsanmateo.ecodog.observer.SujetoEstado
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Crea los objetos que viven mientras viva la app. */
class EcodogApplication : Application() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    lateinit var repositorio: Repositorio
        private set
    lateinit var seguimiento: SeguimientoSimulado
        private set
    val sujeto = SujetoEstado()

    override fun onCreate() {
        super.onCreate()
        val dao = EcodogDatabase.crear(this).dao()
        repositorio = Repositorio(this, dao)
        seguimiento = SeguimientoSimulado(dao, sujeto, scope)
        sujeto.suscribir(NotificacionObserver(this) { repositorio.usuarioId })
    }
}
