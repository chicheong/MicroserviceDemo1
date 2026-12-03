import { AccountType } from 'app/shared/model/enumerations/account-type.model';

export interface IMyAccount {
  id?: number;
  balance?: number | null;
  type?: keyof typeof AccountType | null;
}

export const defaultValue: Readonly<IMyAccount> = {};
