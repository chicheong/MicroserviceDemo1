import { IMyAccount } from 'app/shared/model/microserviceDemo1/my-account.model';
import { IUser } from 'app/shared/model/user.model';

export interface IUserInfo {
  id?: string;
  accountId?: number | null;
  shopId?: number | null;
  user?: IUser | null;
  defaultAccount?: IMyAccount | null;
}

export const defaultValue: Readonly<IUserInfo> = {};
