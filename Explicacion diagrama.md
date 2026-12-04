# Untitled Diagram documentation
## Summary

- [Introduction](#introduction)
- [Database Type](#database-type)
- [Table Structure](#table-structure)
	- [Usuario](#usuario)
	- [Accesos](#accesos)
	- [Plan_Suscripciones](#plan_suscripciones)
	- [Suscripciones_Usuario](#suscripciones_usuario)
	- [Actividades](#actividades)
	- [Salas](#salas)
	- [Clases](#clases)
	- [Reservas](#reservas)
	- [Pagos](#pagos)
	- [Instructores](#instructores)
	- [Actividades_Instructor](#actividades_instructor)
	- [Invitaciones](#invitaciones)
	- [Catalogo_Servicios](#catalogo_servicios)
	- [Servicios_Usuario](#servicios_usuario)
- [Relationships](#relationships)
- [Database Diagram](#database-diagram)

## Introduction

## Database type

- **Database system:** MSSQL
## Table structure

### Usuario

| Name         | Type         | Settings                       | References                                                  | Note |
| ------------ | ------------ | ------------------------------ | ----------------------------------------------------------- | ---- |
| **id**       | INTEGER      | 🔑 PK, not null, autoincrement | fk_Usuario_id_Servicios_Usuario, fk_Usuario_id_Invitaciones |      |
| **nombre**   | VARCHAR(255) | null                           |                                                             |      |
| **dni**      | VARCHAR(255) | null                           |                                                             |      |
| **email**    | VARCHAR(255) | null                           |                                                             |      |
| **pais**     | VARCHAR(255) | null                           |                                                             |      |
| **telefono** | VARCHAR(255) | null                           |                                                             |      | 


### Accesos

| Name              | Type     | Settings                       | References                            | Note |
| ----------------- | -------- | ------------------------------ | ------------------------------------- | ---- |
| **id**            | INTEGER  | 🔑 PK, not null, autoincrement |                                       |      |
| **id_usuario**    | INTEGER  | null                           | fk_Accesos_usuario_id_Usuario         |      |
| **id_invitacion** | INTEGER  | null                           | fk_Accesos_id_invitacion_Invitaciones |      |
| **check_in**      | DATETIME | null                           |                                       |      |
| **check_out**     | DATETIME | null                           |                                       |      | 


### Plan_Suscripciones

| Name              | Type         | Settings                       | References | Note |
| ----------------- | ------------ | ------------------------------ | ---------- | ---- |
| **id**            | INTEGER      | 🔑 PK, not null, autoincrement |            |      |
| **nombre**        | VARCHAR(255) | null, unique                   |            |      |
| **precio**        | DECIMAL      | null                           |            |      |
| **tipo**          | VARCHAR(255) | null                           |            |      |
| **reglas_acceso** |              | null                           |            |      | 


### Suscripciones_Usuario

| Name               | Type    | Settings                       | References                                                 | Note |
| ------------------ | ------- | ------------------------------ | ---------------------------------------------------------- | ---- |
| **id**             | INTEGER | 🔑 PK, not null, autoincrement |                                                            |      |
| **id_usuario**     | INTEGER | not null                       | fk_Suscripciones_Usuario_id_usuario_Usuario                |      |
| **id_suscripcion** | INTEGER | not null                       | fk_Suscripciones_Usuario_id_suscripcion_Plan_Suscripciones |      |
| **activa**         | TINYINT | null                           |                                                            |      |
| **fecha_inicio**   | DATE    | null                           |                                                            |      |
| **fecha_fin**      | DATE    | null                           |                                                            |      | 


### Actividades

| Name            | Type         | Settings                       | References | Note |
| --------------- | ------------ | ------------------------------ | ---------- | ---- |
| **id**          | INTEGER      | 🔑 PK, not null, autoincrement |            |      |
| **nombre**      | VARCHAR(255) | null                           |            |      |
| **descripcion** | VARCHAR(255) | null                           |            |      |
| **duracion**    | INTEGER      | null                           |            |      | 


### Salas

| Name                | Type         | Settings                       | References | Note |
| ------------------- | ------------ | ------------------------------ | ---------- | ---- |
| **id**              | INTEGER      | 🔑 PK, not null, autoincrement |            |      |
| **nombre**          | VARCHAR(255) | null                           |            |      |
| **capacidad_total** | INTEGER      | null                           |            |      | 


### Clases

| Name              | Type     | Settings                       | References                           | Note |
| ----------------- | -------- | ------------------------------ | ------------------------------------ | ---- |
| **id**            | INTEGER  | 🔑 PK, not null, autoincrement |                                      |      |
| **id_sala**       | INTEGER  | not null                       | fk_clases_id_sala_Salas              |      |
| **id_actividad**  | INTEGER  | not null                       | fk_clases_id_actividad_Actividades   |      |
| **id_instructor** | INTEGER  | not null                       | fk_Clases_id_instructor_Instructores |      |
| **fecha_inicio**  | DATETIME | null                           |                                      |      |
| **fecha_fin**     | DATETIME | null                           |                                      |      |
| **capacidad**     | INTEGER  | null                           |                                      |      | 


### Reservas

| Name               | Type         | Settings                       | References                     | Note |
| ------------------ | ------------ | ------------------------------ | ------------------------------ | ---- |
| **id**             | INTEGER      | 🔑 PK, not null, autoincrement |                                |      |
| **id_clase**       | INTEGER      | not null, unique               | fk_Reservas_id_clase_Clases    |      |
| **id_usuario**     | INTEGER      | not null, unique               | fk_Reservas_id_usuario_Usuario |      |
| **fecha_creacion** | DATETIME     | null                           |                                |      |
| **estado**         | VARCHAR(255) | null                           |                                |      | 


#### Unique constraints
| Name              | Columns              |
| ----------------- | -------------------- |
| Reservas_unique_0 | id_clase, id_usuario |
### Pagos

| Name               | Type         | Settings                       | References                                    | Note |
| ------------------ | ------------ | ------------------------------ | --------------------------------------------- | ---- |
| **id**             | INTEGER      | 🔑 PK, not null, autoincrement |                                               |      |
| **id_usuario**     | INTEGER      | not null                       | fk_Pagos_id_usuario_Usuario                   |      |
| **id_suscripcion** | INTEGER      | null                           | fk_Pagos_id_suscripcion_Suscripciones_Usuario |      |
| **id_servicio**    | INTEGER      | null                           |                                               |      |
| **concepto**       | VARCHAR(255) | not null                       |                                               |      |
| **precio**         | DECIMAL      | null                           |                                               |      |
| **fecha_pago**     | DATETIME     | null                           |                                               |      | 


### Instructores

| Name               | Type         | Settings                       | References | Note |
| ------------------ | ------------ | ------------------------------ | ---------- | ---- |
| **id**             | INTEGER      | 🔑 PK, not null, autoincrement |            |      |
| **nombre**         | VARCHAR(255) | null                           |            |      |
| **telefono**       | VARCHAR(255) | null                           |            |      |
| **especialidades** | VARCHAR(255) | null                           |            |      |
| **activo**         | TINYINT      | null                           |            |      | 


### Actividades_Instructor

| Name              | Type    | Settings                       | References                                           | Note |
| ----------------- | ------- | ------------------------------ | ---------------------------------------------------- | ---- |
| **id**            | INTEGER | 🔑 PK, not null, autoincrement |                                                      |      |
| **id_actividad**  | INTEGER | not null                       | fk_Actividades_Instructor_id_actividad_Actividades   |      |
| **id_instructor** | INTEGER | not null                       | fk_Actividades_Instructor_id_instructor_Instructores |      | 


#### Unique constraints
| Name                            | Columns                     |
| ------------------------------- | --------------------------- |
| Actividades_Instructor_unique_0 | id_actividad, id_instructor |
### Invitaciones

| Name                 | Type         | Settings                       | References | Note |
| -------------------- | ------------ | ------------------------------ | ---------- | ---- |
| **id**               | INTEGER      | 🔑 PK, not null, autoincrement |            |      |
| **id_usuario**       | INTEGER      | not null                       |            |      |
| **codigo_qr**        | VARCHAR(255) | null                           |            |      |
| **fecha_creacion**   | DATETIME     | null                           |            |      |
| **fecha_expiracion** | DATETIME     | null                           |            |      |
| **estado**           | VARCHAR(255) | null                           |            |      | 


### Catalogo_Servicios

| Name             | Type         | Settings                       | References                                 | Note |
| ---------------- | ------------ | ------------------------------ | ------------------------------------------ | ---- |
| **id**           | INTEGER      | 🔑 PK, not null, autoincrement | fk_Catalogo_Servicios_id_Servicios_Usuario |      |
| **nombre**       | VARCHAR(255) | null                           |                                            |      |
| **tipo**         | VARCHAR(255) | null                           |                                            |      |
| **num_sesiones** | INTEGER      | null                           |                                            |      |
| **precio**       | DECIMAL      | null                           |                                            |      | 


### Servicios_Usuario

| Name                | Type     | Settings                       | References                    | Note |
| ------------------- | -------- | ------------------------------ | ----------------------------- | ---- |
| **id**              | INTEGER  | 🔑 PK, not null, autoincrement | fk_Servicios_Usuario_id_Pagos |      |
| **id_usuario**      | INTEGER  | null                           |                               |      |
| **id_servicio**     | INTEGER  | null                           |                               |      |
| **num_sesiones**    | INTEGER  | null                           |                               |      |
| **fecha_compra**    | DATETIME | null                           |                               |      |
| **fecha_caducidad** | DATETIME | null                           |                               |      | 


## Relationships

- **Accesos to Usuario**: many_to_one
- **Suscripciones_Usuario to Usuario**: many_to_one
- **Suscripciones_Usuario to Plan_Suscripciones**: many_to_one
- **Clases to Actividades**: many_to_one
- **Clases to Salas**: many_to_one
- **Reservas to Clases**: many_to_one
- **Reservas to Usuario**: many_to_one
- **Pagos to Suscripciones_Usuario**: many_to_one
- **Clases to Instructores**: many_to_one
- **Actividades_Instructor to Actividades**: many_to_one
- **Actividades_Instructor to Instructores**: many_to_one
- **Pagos to Usuario**: many_to_one
- **Usuario to Servicios_Usuario**: one_to_many
- **Catalogo_Servicios to Servicios_Usuario**: one_to_many
- **Servicios_Usuario to Pagos**: one_to_many
- **Usuario to Invitaciones**: one_to_many
- **Accesos to Invitaciones**: one_to_one

## Database Diagram

```mermaid
erDiagram
	Accesos }o--|| Usuario : references
	Suscripciones_Usuario }o--|| Usuario : references
	Suscripciones_Usuario }o--|| Plan_Suscripciones : references
	Clases }o--|| Actividades : references
	Clases }o--|| Salas : references
	Reservas }o--|| Clases : references
	Reservas }o--|| Usuario : references
	Pagos }o--|| Suscripciones_Usuario : references
	Clases }o--|| Instructores : references
	Actividades_Instructor }o--|| Actividades : references
	Actividades_Instructor }o--|| Instructores : references
	Pagos }o--|| Usuario : references
	Usuario ||--o{ Servicios_Usuario : references
	Catalogo_Servicios ||--o{ Servicios_Usuario : references
	Servicios_Usuario ||--o{ Pagos : references
	Usuario ||--o{ Invitaciones : references
	Accesos ||--|| Invitaciones : references

	Usuario {
		INTEGER id
		VARCHAR(255) nombre
		VARCHAR(255) dni
		VARCHAR(255) email
		VARCHAR(255) pais
		VARCHAR(255) telefono
	}

	Accesos {
		INTEGER id
		INTEGER id_usuario
		INTEGER id_invitacion
		DATETIME check_in
		DATETIME check_out
	}

	Plan_Suscripciones {
		INTEGER id
		VARCHAR(255) nombre
		DECIMAL precio
		VARCHAR(255) tipo
		 reglas_acceso
	}

	Suscripciones_Usuario {
		INTEGER id
		INTEGER id_usuario
		INTEGER id_suscripcion
		TINYINT activa
		DATE fecha_inicio
		DATE fecha_fin
	}

	Actividades {
		INTEGER id
		VARCHAR(255) nombre
		VARCHAR(255) descripcion
		INTEGER duracion
	}

	Salas {
		INTEGER id
		VARCHAR(255) nombre
		INTEGER capacidad_total
	}

	Clases {
		INTEGER id
		INTEGER id_sala
		INTEGER id_actividad
		INTEGER id_instructor
		DATETIME fecha_inicio
		DATETIME fecha_fin
		INTEGER capacidad
	}

	Reservas {
		INTEGER id
		INTEGER id_clase
		INTEGER id_usuario
		DATETIME fecha_creacion
		VARCHAR(255) estado
	}

	Pagos {
		INTEGER id
		INTEGER id_usuario
		INTEGER id_suscripcion
		INTEGER id_servicio
		VARCHAR(255) concepto
		DECIMAL precio
		DATETIME fecha_pago
	}

	Instructores {
		INTEGER id
		VARCHAR(255) nombre
		VARCHAR(255) telefono
		VARCHAR(255) especialidades
		TINYINT activo
	}

	Actividades_Instructor {
		INTEGER id
		INTEGER id_actividad
		INTEGER id_instructor
	}

	Invitaciones {
		INTEGER id
		INTEGER id_usuario
		VARCHAR(255) codigo_qr
		DATETIME fecha_creacion
		DATETIME fecha_expiracion
		VARCHAR(255) estado
	}

	Catalogo_Servicios {
		INTEGER id
		VARCHAR(255) nombre
		VARCHAR(255) tipo
		INTEGER num_sesiones
		DECIMAL precio
	}

	Servicios_Usuario {
		INTEGER id
		INTEGER id_usuario
		INTEGER id_servicio
		INTEGER num_sesiones
		DATETIME fecha_compra
		DATETIME fecha_caducidad
	}
```