import { getServerSession } from "next-auth";
import { authOptions, UserRole, UserPlan, FeatureKey, hasEntitlement } from "@/lib/auth";
import { ApiErrorEnvelope } from "@/lib/validation/apiSchemas";
import { NextResponse } from "next/server";

export interface AuthenticatedUser {
  id: string;
  email: string;
  role: UserRole;
  plan: UserPlan;
}

export async function getAuthSession(): Promise<AuthenticatedUser | null> {
  try {
    const session = await getServerSession(authOptions);
    if (!session || !session.user) return null;

    const u = session.user as unknown as {
      id: string;
      email: string;
      role: UserRole;
      plan: UserPlan;
    };

    return {
      id: u.id,
      email: u.email,
      role: u.role || "user",
      plan: u.plan || "explorer",
    };
  } catch {
    // Handles execution outside request scope or when session is absent
    return null;
  }
}

export async function requireUser(): Promise<AuthenticatedUser | NextResponse> {
  const user = await getAuthSession();
  if (!user) {
    const errorBody: ApiErrorEnvelope = {
      error: {
        code: "UNAUTHORIZED",
        message: "Authentication required to access this resource.",
        actionableSteps: ["Sign in at /account or via email credentials."],
      },
    };
    return NextResponse.json(errorBody, { status: 401 });
  }
  return user;
}

export async function requireAdmin(): Promise<AuthenticatedUser | NextResponse> {
  const userOrResponse = await requireUser();
  if (userOrResponse instanceof NextResponse) {
    return userOrResponse; // 401 Unauthorized
  }

  if (userOrResponse.role !== "admin") {
    const errorBody: ApiErrorEnvelope = {
      error: {
        code: "FORBIDDEN",
        message: "Restricted area: Administrator privilege required.",
        actionableSteps: ["Sign in as an administrator account."],
      },
    };
    return NextResponse.json(errorBody, { status: 403 });
  }

  return userOrResponse;
}

export async function requireEntitlement(
  feature: FeatureKey
): Promise<AuthenticatedUser | NextResponse> {
  const userOrResponse = await requireUser();
  if (userOrResponse instanceof NextResponse) {
    return userOrResponse;
  }

  const { plan, role } = userOrResponse;
  if (!hasEntitlement(plan, role, feature)) {
    const errorBody: ApiErrorEnvelope = {
      error: {
        code: "FORBIDDEN",
        message: `Plan entitlement required: "${feature}" is not available on the "${plan}" plan.`,
        actionableSteps: [
          `Upgrade plan from "${plan}" to access "${feature}".`,
        ],
      },
    };
    return NextResponse.json(errorBody, { status: 403 });
  }

  return userOrResponse;
}
