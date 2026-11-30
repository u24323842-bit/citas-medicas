/**
 * Entorno de produccion (build de Vercel). La URL de la API se toma de la
 * variable NG_APP_API_URL si el build la define (ver scripts/configurar-entorno.js);
 * de lo contrario se usa el servicio publicado en Render.
 */
export const environment = {
  produccion: true,
  apiUrl: 'https://citas-medicas-api.onrender.com/api'
};
