import { codeLookup, refusalCheck } from "@cantilevr/canja-api-mutator";
import * as schemas from "./generated/api.zod.ts";
import { codesOf, fieldsOf, refusalCodes, refusalsOf } from "./generated/extras.ts";

export * from "./generated/api.ts";
export * from "./generated/extras.ts";
export { schemas };
export {
  configure,
  CanjaApiError,
  clientCodes,
  type ClientCode,
  type FieldRefusal,
  type CanjaRequestInit,
  type Settings,
} from "@cantilevr/canja-api-mutator";

export const codeOf = codeLookup(schemas, fieldsOf, codesOf, refusalsOf);

export const isRefusal = refusalCheck(refusalCodes);
