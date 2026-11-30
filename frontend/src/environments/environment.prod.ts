/**
 * Entorno de produccion. La API se consume en el mismo origen (/api):
 *  - en Docker Compose, nginx reenvia /api al contenedor de la API;
 *  - en Vercel, vercel.json reenvia /api a la API publicada en Render.
 * Asi el mismo build sirve en ambos despliegues y no hace falta CORS.
 */
export const environment = {
  produccion: true,
  apiUrl: '/api'
};
