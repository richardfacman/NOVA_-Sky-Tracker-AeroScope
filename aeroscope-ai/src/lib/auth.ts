import { NextAuthOptions } from "next-auth";
import CredentialsProvider from "next-auth/providers/credentials";
import bcrypt from "bcryptjs";
import { db } from "@/db";
import { users } from "@/db/schema";
import { eq } from "drizzle-orm";
import { UserRole, UserPlan } from "./plans";

export * from "./plans";

export function getValidNextAuthSecret(): string {
  const secret = process.env.NEXTAUTH_SECRET;
  const isProd = process.env.NODE_ENV === "production";
  const isBuildPhase = process.env.NEXT_PHASE === "phase-production-build" || process.env.NEXT_BUILD === "true";

  if (!secret || secret.length < 32) {
    if (isProd) {
      if (isBuildPhase && !secret) {
        return "build_phase_default_nextauth_secret_key_32_chars";
      }
      throw new Error(
        "CRITICAL SECURITY ERROR: NEXTAUTH_SECRET environment variable is missing or shorter than 32 characters in production."
      );
    }
    if (typeof console !== "undefined") {
      console.warn(
        "SECURITY WARNING: NEXTAUTH_SECRET is missing or shorter than 32 characters in development."
      );
    }
  }

  return secret || "";
}

export const authOptions: NextAuthOptions = {
  secret: getValidNextAuthSecret(),
  session: {
    strategy: "jwt",
  },
  providers: [
    CredentialsProvider({
      name: "Email & Password",
      credentials: {
        email: { label: "Email", type: "email", placeholder: "pilot@aeroscope.ai" },
        password: { label: "Password", type: "password" },
      },
      async authorize(credentials) {
        if (!credentials?.email || !credentials?.password) {
          throw new Error("Email and password are required.");
        }

        const [foundUser] = await db
          .select()
          .from(users)
          .where(eq(users.email, credentials.email.toLowerCase().trim()))
          .limit(1);

        if (!foundUser || !foundUser.passwordHash) {
          throw new Error("Invalid email or password.");
        }

        const isValid = await bcrypt.compare(credentials.password, foundUser.passwordHash);
        if (!isValid) {
          throw new Error("Invalid email or password.");
        }

        return {
          id: foundUser.id,
          email: foundUser.email,
          role: (foundUser.role || "user") as UserRole,
          plan: (foundUser.plan || "explorer") as UserPlan,
        };
      },
    }),
  ],
  callbacks: {
    async jwt({ token, user }) {
      if (user) {
        token.id = user.id;
        token.role = (user as unknown as { role: UserRole }).role;
        token.plan = (user as unknown as { plan: UserPlan }).plan;
      }
      return token;
    },
    async session({ session, token }) {
      if (session.user) {
        (session.user as unknown as { id: string }).id = token.id as string;
        (session.user as unknown as { role: UserRole }).role = (token.role || "user") as UserRole;
        (session.user as unknown as { plan: UserPlan }).plan = (token.plan || "explorer") as UserPlan;
      }
      return session;
    },
  },
  pages: {
    signIn: "/account",
  },
};
