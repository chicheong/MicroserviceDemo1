import myAccount from 'app/entities/microserviceDemo1/my-account/my-account.reducer';
import userInfo from 'app/entities/microserviceDemo1/user-info/user-info.reducer';
/* jhipster-needle-add-reducer-import - JHipster will add reducer here */

const entitiesReducers = {
  userInfo,
  myAccount,
  // jhipster-needle-add-reducer-combine - JHipster will add reducer here
};

export default entitiesReducers;
