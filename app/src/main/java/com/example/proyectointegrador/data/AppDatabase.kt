package com.example.proyectointegrador.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Cita::class, Producto::class, Empleada::class, Servicio::class, Clienta::class, Bitacora::class, Estacion::class, MovimientoInventario::class, Renta::class, VentaProducto::class, Usuario::class],
    version = 15,
    exportSchema = true   // guarda el esquema en app/schemas para poder hacer migraciones
)
@TypeConverters(Convertidores::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun citaDao(): CitaDao
    abstract fun productoDao(): ProductoDao
    abstract fun empleadaDao(): EmpleadaDao
    abstract fun servicioDao(): ServicioDao
    abstract fun clientaDao(): ClientaDao
    abstract fun bitacoraDao(): BitacoraDao
    abstract fun estacionDao(): EstacionDao
    abstract fun movimientoInventarioDao(): MovimientoInventarioDao
    abstract fun rentaDao(): RentaDao
    abstract fun ventaProductoDao(): VentaProductoDao
    abstract fun usuarioDao(): UsuarioDao

    companion object {
        const val NOMBRE = "salon_db"

        @Volatile private var INSTANCE: AppDatabase? = null

        // Se cierra antes de restaurar un respaldo; la siguiente vez se vuelve a abrir
        fun cerrar() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    NOMBRE
                )
                    // Solo se permite borrar al venir de versiones viejas (1 a 3),
                    // que no tenían esquema guardado. De la 4 en adelante se usan migraciones.
                    .fallbackToDestructiveMigrationFrom(true, 1, 2, 3)
                    .addMigrations(MIGRACION_4_5, MIGRACION_5_6, MIGRACION_6_7, MIGRACION_7_8, MIGRACION_8_9, MIGRACION_9_10, MIGRACION_10_11, MIGRACION_11_12, MIGRACION_12_13, MIGRACION_13_14, MIGRACION_14_15)
                    .addCallback(DatosIniciales)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    // Versión 4 -> 5: se agrega a las citas la columna del % de comisión.
    // Solo agrega la columna; no se borra ninguna cita.
    private object MIGRACION_4_5 : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE citas ADD COLUMN porcentajeComision REAL NOT NULL DEFAULT 0")
        }
    }

    // Versión 5 -> 6: tabla de clientas y su id en cada cita.
    // Con las citas que ya existían se crea una clienta por cada celular.
    private object MIGRACION_5_6 : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `clientas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, `celular` TEXT NOT NULL, `notas` TEXT NOT NULL, `fechaAlta` TEXT NOT NULL)"
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_clientas_celular` ON `clientas` (`celular`)")
            db.execSQL("ALTER TABLE citas ADD COLUMN clientaId INTEGER")
            db.execSQL(
                "INSERT OR IGNORE INTO clientas (nombre, celular, notas, fechaAlta) " +
                        "SELECT nombreClienta, TRIM(celular), '', MIN(fecha) FROM citas GROUP BY TRIM(celular)"
            )
            db.execSQL("UPDATE citas SET clientaId = (SELECT id FROM clientas WHERE clientas.celular = TRIM(citas.celular))")
        }
    }

    // Versión 6 -> 7: fecha del anticipo y nota de la visita en las citas.
    // A las citas que ya tenían anticipo se les pone la fecha de la cita.
    private object MIGRACION_6_7 : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE citas ADD COLUMN fechaAnticipo TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE citas ADD COLUMN nota TEXT NOT NULL DEFAULT ''")
            db.execSQL("UPDATE citas SET fechaAnticipo = fecha WHERE anticipo = 1")
        }
    }

    // Versión 7 -> 8: tabla de la bitácora de movimientos
    private object MIGRACION_7_8 : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `bitacora` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`fechaHora` TEXT NOT NULL, `tipo` TEXT NOT NULL, `descripcion` TEXT NOT NULL, `usuario` TEXT NOT NULL)"
            )
        }
    }

    // Versión 8 -> 9: motivo de cancelación en citas y la cita de cada movimiento
    private object MIGRACION_8_9 : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE citas ADD COLUMN motivoCancelacion TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE bitacora ADD COLUMN citaId INTEGER")
        }
    }

    // Versión 9 -> 10: estaciones de trabajo y la estación de cada cita
    private object MIGRACION_9_10 : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `estaciones` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, `modulo` TEXT NOT NULL, `activa` INTEGER NOT NULL)"
            )
            db.execSQL("ALTER TABLE citas ADD COLUMN estacionId INTEGER")
            insertarEstaciones(db)
        }
    }

    // Versión 10 -> 11: marca del producto e historial de movimientos de inventario
    private object MIGRACION_10_11 : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE productos ADD COLUMN marca TEXT NOT NULL DEFAULT ''")
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `movimientos_inventario` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`productoId` INTEGER NOT NULL, `tipo` TEXT NOT NULL, `cantidad` INTEGER NOT NULL, " +
                        "`precioUnitario` REAL NOT NULL, `fecha` TEXT NOT NULL)"
            )
        }
    }

    // Versión 11 -> 12: rentas de accesorios
    private object MIGRACION_11_12 : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `rentas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`productoId` INTEGER NOT NULL, `nombreProducto` TEXT NOT NULL, `nombreClienta` TEXT NOT NULL, " +
                        "`celular` TEXT NOT NULL, `precio` REAL NOT NULL, `fechaEntrega` TEXT NOT NULL, " +
                        "`fechaDevolucion` TEXT NOT NULL, `devuelto` INTEGER NOT NULL, `fechaDevuelto` TEXT NOT NULL)"
            )
        }
    }

    // Versión 12 -> 13: productos vendidos en cada cita
    private object MIGRACION_12_13 : Migration(12, 13) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE citas ADD COLUMN totalProductos REAL NOT NULL DEFAULT 0")
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `ventas_producto` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`citaId` INTEGER NOT NULL, `productoId` INTEGER NOT NULL, `nombre` TEXT NOT NULL, " +
                        "`cantidad` INTEGER NOT NULL, `precioUnitario` REAL NOT NULL)"
            )
        }
    }

    // Versión 13 -> 14: % de comisión de los productos
    private object MIGRACION_13_14 : Migration(13, 14) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE productos ADD COLUMN porcentajeComision REAL NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE ventas_producto ADD COLUMN porcentajeComision REAL NOT NULL DEFAULT 0")
        }
    }

    // Versión 14 -> 15: usuarios con contraseña cifrada y rol.
    // La administradora inicial la crea la app al abrir (UsuarioRepository).
    private object MIGRACION_14_15 : Migration(14, 15) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `usuarios` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`usuario` TEXT NOT NULL, `nombre` TEXT NOT NULL, `hash` TEXT NOT NULL, `sal` TEXT NOT NULL, " +
                        "`rol` TEXT NOT NULL, `empleada` TEXT NOT NULL, `activo` INTEGER NOT NULL)"
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_usuarios_usuario` ON `usuarios` (`usuario`)")
        }
    }

    // Al crear la base por primera vez se cargan las empleadas y servicios
    // que antes estaban escritos en FormularioScreen.
    private object DatosIniciales : RoomDatabase.Callback() {
        // Cada vez que se abre la base: si la tabla de empleadas está vacía,
        // se cargan los datos iniciales. Así funciona aunque la base ya existiera.
        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            val cursor = db.query("SELECT COUNT(*) FROM empleadas")
            cursor.moveToFirst()
            val cuantas = cursor.getInt(0)
            cursor.close()
            if (cuantas == 0) onCreate(db)
        }

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            val empleadas = listOf(
                "Adriana" to "MAQUILLAJE",
                "Alba" to "CABELLO,TRATAMIENTOS",
                "Ana" to "MAQUILLAJE,CABELLO,TRATAMIENTOS",
                "Fernanda Cruz" to "MAQUILLAJE",
                "Fernanda Olgin" to "UNAS",
                "Karen" to "UNAS,CABELLO,TRATAMIENTOS",
                "Rocio" to "CABELLO,TRATAMIENTOS"
            )
            empleadas.forEach { (nombre, modulos) ->
                db.execSQL(
                    "INSERT INTO empleadas (nombre, modulos, activa) VALUES (?, ?, 1)",
                    arrayOf<Any?>(nombre, modulos)
                )
            }
            // Precio y duración de ejemplo: se ajustan desde la app
            val servicios = listOf(
                "Uñas" to "UNAS",
                "Maquillaje" to "MAQUILLAJE",
                "Peinado" to "CABELLO",
                "Tinte" to "CABELLO",
                "Keratina" to "CABELLO",
                "Tratamiento" to "TRATAMIENTOS"
            )
            servicios.forEach { (nombre, modulo) ->
                db.execSQL(
                    "INSERT INTO servicios (nombre, modulo, precioBase, duracionMinutos, porcentajeComision, activo) " +
                            "VALUES (?, ?, 0.0, 60, 0.30, 1)",
                    arrayOf<Any?>(nombre, modulo)
                )
            }
            insertarEstaciones(db)
        }
    }
}

// Estaciones con las que arranca el salón; se cambian desde el catálogo
private fun insertarEstaciones(db: SupportSQLiteDatabase) {
    val estaciones = listOf(
        "Silla de cabello 1" to "CABELLO",
        "Silla de cabello 2" to "CABELLO",
        "Mesa de uñas" to "UNAS",
        "Cabina de maquillaje" to "MAQUILLAJE",
        "Cabina de tratamientos" to "TRATAMIENTOS"
    )
    estaciones.forEach { (nombre, modulo) ->
        db.execSQL(
            "INSERT INTO estaciones (nombre, modulo, activa) VALUES (?, ?, 1)",
            arrayOf<Any?>(nombre, modulo)
        )
    }
}
