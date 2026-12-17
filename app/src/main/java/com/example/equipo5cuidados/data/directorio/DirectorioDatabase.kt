package com.example.equipo5cuidados.data.directorio

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.equipo5cuidados.data.directorio.dao.AreaDao
import com.example.equipo5cuidados.data.directorio.dao.ContactoDao
import com.example.equipo5cuidados.data.directorio.dao.DirectorioDao
import com.example.equipo5cuidados.data.directorio.dao.RolDao
import com.example.equipo5cuidados.data.directorio.dao.UsuarioDao
import com.example.equipo5cuidados.data.directorio.dao.UsuarioRolDao
import com.example.equipo5cuidados.data.directorio.entity.AreaEntity
import com.example.equipo5cuidados.data.directorio.entity.ContactoEntity
import com.example.equipo5cuidados.data.directorio.entity.RolEntity
import com.example.equipo5cuidados.data.directorio.entity.UsuarioEntity
import com.example.equipo5cuidados.data.directorio.entity.UsuarioRolEntity

@Database(
    entities = [
        AreaEntity::class,
        UsuarioEntity::class,
        ContactoEntity::class,
        RolEntity::class,
        UsuarioRolEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DirectorioDatabase : RoomDatabase() {

    abstract fun areaDao(): AreaDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun contactoDao(): ContactoDao
    abstract fun rolDao(): RolDao
    abstract fun usuarioRolDao(): UsuarioRolDao
    abstract fun directorioDao(): DirectorioDao

    companion object {
        private const val NOMBRE = "directorio_usuarios.db"

        @Volatile
        private var INSTANCE: DirectorioDatabase? = null

        fun obtener(context: Context): DirectorioDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DirectorioDatabase::class.java,
                    NOMBRE
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }

    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            poblarDatosIniciales(db)
        }

        private fun poblarDatosIniciales(db: SupportSQLiteDatabase) {
            db.beginTransaction()
            try {
                // Áreas (8)
                db.execSQL("""
                    INSERT INTO area (id, codigo, nombre, area_padre_id, ubicacion) VALUES
                     (1, 'GG',   'Gerencia General',          NULL, 'Edificio central - Piso 5'),
                     (2, 'TI',   'Tecnología e Innovación',   1,    'Edificio central - Piso 3'),
                     (3, 'DEV',  'Desarrollo de Software',    2,    'Edificio central - Piso 3'),
                     (4, 'INF',  'Infraestructura y Soporte', 2,    'Edificio central - Piso 3'),
                     (5, 'RRHH', 'Talento Humano',            1,    'Edificio central - Piso 2'),
                     (6, 'FIN',  'Finanzas',                  1,    'Edificio central - Piso 4'),
                     (7, 'COM',  'Comercial',                 1,    'Edificio central - Piso 1'),
                     (8, 'LOG',  'Logística',                 1,    'Almacén El Alto');
                """.trimIndent())

                // Usuarios (16)
                db.execSQL("""
                    INSERT INTO usuario (id, username, email, nombres, apellidos, cargo, area_id, jefe_id, fecha_ingreso, estado) VALUES
                     ( 1, 'cmendoza',   'carla.mendoza@empresa.com',     'Carla',    'Mendoza Ríos',      'Gerente General',             1, NULL, '2015-03-01', 'ACTIVO'),
                     ( 2, 'jperez',     'jorge.perez@empresa.com',       'Jorge',    'Pérez Aguilar',     'Jefe de Tecnología',          2, 1,    '2019-08-15', 'ACTIVO'),
                     ( 3, 'dchoque',    'diego.choque@empresa.com',      'Diego',    'Choque Limachi',    'Líder de Desarrollo',         3, 2,    '2020-05-04', 'ACTIVO'),
                     ( 4, 'lquispe',    'lucia.quispe@empresa.com',      'Lucía',    'Quispe Mamani',     'Desarrolladora Full Stack',   3, 3,    '2023-02-01', 'ACTIVO'),
                     ( 5, 'mrojas',     'marco.rojas@empresa.com',       'Marco',    'Rojas Vargas',      'Analista de QA',              3, 3,    '2024-06-10', 'ACTIVO'),
                     ( 6, 'vgutierrez', 'valeria.gutierrez@empresa.com', 'Valeria',  'Gutiérrez Soria',   'Desarrolladora Mobile',       3, 3,    '2022-09-12', 'VACACIONES'),
                     ( 7, 'rmamani',    'rodrigo.mamani@empresa.com',    'Rodrigo',  'Mamani Ticona',     'Administrador de Redes',      4, 2,    '2018-11-20', 'ACTIVO'),
                     ( 8, 'pcondori',   'paola.condori@empresa.com',     'Paola',    'Condori Apaza',     'Técnica de Soporte',          4, 7,    '2025-01-13', 'ACTIVO'),
                     ( 9, 'aflores',    'andrea.flores@empresa.com',     'Andrea',   'Flores Cruz',       'Jefa de Talento Humano',      5, 1,    '2021-01-04', 'ACTIVO'),
                     (10, 'mibanez',    'mariela.ibanez@empresa.com',    'Mariela',  'Ibáñez Rocha',      'Analista de Talento Humano',  5, 9,    '2022-03-07', 'INACTIVO'),
                     (11, 'fsalazar',   'fernando.salazar@empresa.com',  'Fernando', 'Salazar Ortiz',     'Jefe de Finanzas',            6, 1,    '2017-07-17', 'ACTIVO'),
                     (12, 'nvaca',      'natalia.vaca@empresa.com',      'Natalia',  'Vaca Suárez',       'Contadora',                   6, 11,   '2020-10-01', 'LICENCIA'),
                     (13, 'earce',      'erick.arce@empresa.com',        'Erick',    'Arce Villarroel',   'Jefe Comercial',              7, 1,    '2016-04-25', 'ACTIVO'),
                     (14, 'gtorrez',    'gabriela.torrez@empresa.com',   'Gabriela', 'Torrez Medina',     'Ejecutiva de Ventas',         7, 13,   '2023-08-21', 'ACTIVO'),
                     (15, 'hlopez',     'hugo.lopez@empresa.com',        'Hugo',     'López Camacho',     'Jefe de Logística',           8, 1,    '2019-02-11', 'ACTIVO'),
                     (16, 'svillca',    'santiago.villca@empresa.com',   'Santiago', 'Villca Huanca',     'Encargado de Almacén',        8, 15,   '2024-01-08', 'ACTIVO');
                """.trimIndent())

                // Contactos (31)
                db.execSQL("""
                    INSERT INTO contacto (usuario_id, tipo, valor, visible, es_principal) VALUES
                     ( 1, 'INTERNO',  '500',            1, 1),
                     ( 1, 'CELULAR',  '+59170000001',   0, 1),
                     ( 2, 'INTERNO',  '301',            1, 1),
                     ( 2, 'CELULAR',  '+59170000002',   1, 1),
                     ( 2, 'TEAMS',    'jorge.perez@empresa.com', 1, 1),
                     ( 3, 'INTERNO',  '310',            1, 1),
                     ( 3, 'CELULAR',  '+59170000003',   1, 1),
                     ( 4, 'INTERNO',  '315',            1, 1),
                     ( 4, 'TEAMS',    'lucia.quispe@empresa.com', 1, 1),
                     ( 5, 'INTERNO',  '316',            1, 1),
                     ( 6, 'INTERNO',  '317',            1, 1),
                     ( 6, 'WHATSAPP', '+59170000006',   1, 1),
                     ( 7, 'INTERNO',  '320',            1, 1),
                     ( 7, 'CELULAR',  '+59170000007',   1, 1),
                     ( 8, 'INTERNO',  '321',            1, 1),
                     ( 8, 'CELULAR',  '+59170000008',   1, 1),
                     ( 8, 'FIJO',     '+5912234567',    1, 1),
                     ( 9, 'INTERNO',  '210',            1, 1),
                     ( 9, 'CELULAR',  '+59170000009',   1, 1),
                     (10, 'INTERNO',  '211',            1, 1),
                     (11, 'INTERNO',  '400',            1, 1),
                     (11, 'CELULAR',  '+59170000011',   0, 1),
                     (12, 'INTERNO',  '401',            1, 1),
                     (13, 'INTERNO',  '100',            1, 1),
                     (13, 'CELULAR',  '+59170000013',   1, 1),
                     (14, 'INTERNO',  '101',            1, 1),
                     (14, 'WHATSAPP', '+59170000014',   1, 1),
                     (15, 'INTERNO',  '600',            1, 1),
                     (15, 'CELULAR',  '+59170000015',   1, 1),
                     (16, 'INTERNO',  '601',            1, 1),
                     (16, 'CELULAR',  '+59170000016',   1, 1);
                """.trimIndent())

                // Roles (4)
                db.execSQL("""
                    INSERT INTO rol (id, codigo, nombre, descripcion) VALUES
                     (1, 'ADMIN',     'Administrador', 'Gestiona usuarios, áreas y roles'),
                     (2, 'EDITOR',    'Editor',        'Puede editar fichas del directorio'),
                     (3, 'APROBADOR', 'Aprobador',     'Aprueba altas y bajas de personal'),
                     (4, 'CONSULTA',  'Consulta',      'Solo lectura del directorio');
                """.trimIndent())

                // Asignación de roles
                db.execSQL("""
                    INSERT INTO usuario_rol (usuario_id, rol_id, asignado_por)
                    SELECT id, 4, 2 FROM usuario;
                """.trimIndent())

                db.execSQL("""
                    INSERT INTO usuario_rol (usuario_id, rol_id, asignado_por) VALUES
                     (2,  1, 1),
                     (7,  1, 2),
                     (9,  2, 2),
                     (10, 2, 9),
                     (1,  3, 2),
                     (9,  3, 1);
                """.trimIndent())

                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }
}
