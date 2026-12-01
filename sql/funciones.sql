CREATE OR REPLACE FUNCTION fn_listar_grupos_detalle()
RETURNS TABLE (id_grupo INT, materia TEXT, docente TEXT, aula TEXT, horario TEXT)
AS $$
    SELECT g.id_grupo,
           m.nombre_materia::TEXT,
           d.nombre::TEXT,
           g.aula::TEXT,
           g.horario::TEXT
    FROM grupo g
    JOIN materia m ON m.id_materia = g.id_materia
    JOIN docente d ON d.id_docente = g.id_docente
    ORDER BY g.id_grupo;
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION fn_promedio_grupo(p_id_grupo INT)
RETURNS NUMERIC
AS $$
    SELECT COALESCE(ROUND(AVG(nota_final)::NUMERIC, 2), 0)
    FROM inscripcion_curso
    WHERE id_grupo = p_id_grupo;
$$ LANGUAGE sql;