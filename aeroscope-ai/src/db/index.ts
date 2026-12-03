import { drizzle } from "drizzle-orm/node-postgres";
import { Pool } from "pg";
import * as schema from "./schema";

const connectionString =
  process.env.DATABASE_URL ||
  "postgresql://postgres:postgrespassword@localhost:5432/aeroscope";

const pool = new Pool({
  connectionString,
});

export const db = drizzle(pool, { schema });
export { pool };
