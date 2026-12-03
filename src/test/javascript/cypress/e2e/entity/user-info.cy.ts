import {
  entityConfirmDeleteButtonSelector,
  entityCreateButtonSelector,
  entityCreateCancelButtonSelector,
  entityCreateSaveButtonSelector,
  entityDeleteButtonSelector,
  entityDetailsBackButtonSelector,
  entityDetailsButtonSelector,
  entityEditButtonSelector,
  entityTableSelector,
} from '../../support/entity';

describe('UserInfo e2e test', () => {
  const userInfoPageUrl = '/microservicedemo1/user-info';
  let username: string;
  let password: string;
  // const userInfoSample = {};

  let userInfo;
  // let user;

  before(() => {
    cy.credentials().then(credentials => {
      ({ username, password } = credentials);
    });
  });

  beforeEach(() => {
    cy.login(username, password);
  });

  /* Disabled due to incompatibility
  beforeEach(() => {
    // create an instance at the required relationship entity:
    cy.authenticatedRequest({
      method: 'POST',
      url: '/services/microservicedemo1/api/users',
      body: {"id":"52edc7ab-0ad0-43ee-a076-abc2b570c184","login":"Kevon_Schumm22","firstName":"Ima","lastName":"Reilly","email":"Raymundo49@yahoo.com","langKey":"unethicall","imageUrl":"mainstream mmm capsize"},
    }).then(({ body }) => {
      user = body;
    });
  });
   */

  beforeEach(() => {
    cy.intercept('GET', '/services/microservicedemo1/api/user-infos+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/services/microservicedemo1/api/user-infos').as('postEntityRequest');
    cy.intercept('DELETE', '/services/microservicedemo1/api/user-infos/*').as('deleteEntityRequest');
  });

  /* Disabled due to incompatibility
  beforeEach(() => {
    // Simulate relationships api for better performance and reproducibility.
    cy.intercept('GET', '/services/microservicedemo1/api/users', {
      statusCode: 200,
      body: [user],
    });

    cy.intercept('GET', '/services/microservicedemo1/api/my-accounts', {
      statusCode: 200,
      body: [],
    });

  });
   */

  afterEach(() => {
    if (userInfo) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/services/microservicedemo1/api/user-infos/${userInfo.id}`,
      }).then(() => {
        userInfo = undefined;
      });
    }
  });

  /* Disabled due to incompatibility
  afterEach(() => {
    if (user) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/services/microservicedemo1/api/users/${user.id}`,
      }).then(() => {
        user = undefined;
      });
    }
  });
   */

  it('UserInfos menu should load UserInfos page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('microservicedemo1/user-info');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('UserInfo').should('exist');
    cy.location('pathname').should('eq', userInfoPageUrl);
  });

  describe('UserInfo page', () => {
    it('should have translated page title', () => {
      cy.visit(userInfoPageUrl);
      cy.getEntityHeading('UserInfo').should('not.contain', 'microserviceDemo1App.microserviceDemo1UserInfo.home.title');
    });

    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(userInfoPageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create UserInfo page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.location('pathname').should('eq', `${userInfoPageUrl}/new`);
        cy.getEntityCreateUpdateHeading('UserInfo');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', userInfoPageUrl);
      });
    });

    describe('with existing value', () => {
      /* Disabled due to incompatibility
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/services/microservicedemo1/api/user-infos',
          body: {
            ...userInfoSample,
            user: user,
          },
        }).then(({ body }) => {
          userInfo = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/services/microservicedemo1/api/user-infos+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              body: [userInfo],
            }
          ).as('entitiesRequestInternal');
        });

        cy.visit(userInfoPageUrl);

        cy.wait('@entitiesRequestInternal');
      });
       */

      beforeEach(function () {
        cy.visit(userInfoPageUrl);

        cy.wait('@entitiesRequest').then(({ response }) => {
          if (response?.body.length === 0) {
            this.skip();
          }
        });
      });

      it('detail button click should load details UserInfo page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('userInfo');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', userInfoPageUrl);
      });

      it('edit button click should load edit UserInfo page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('UserInfo');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', userInfoPageUrl);
      });

      it('edit button click should load edit UserInfo page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('UserInfo');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', userInfoPageUrl);
      });

      // Reason: cannot create a required entity with relationship with required relationships.
      it.skip('last delete button click should delete instance of UserInfo', () => {
        cy.intercept('GET', '/services/microservicedemo1/api/user-infos/*').as('dialogDeleteRequest');
        cy.get(entityDeleteButtonSelector).last().click();
        cy.wait('@dialogDeleteRequest');
        cy.getEntityDeleteDialogHeading('userInfo').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', userInfoPageUrl);

        userInfo = undefined;
      });
    });
  });

  describe('new UserInfo page', () => {
    beforeEach(() => {
      cy.visit(userInfoPageUrl);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('UserInfo');
    });

    // Reason: cannot create a required entity with relationship with required relationships.
    it.skip('should create an instance of UserInfo', () => {
      cy.get(`[data-cy="accountId"]`).type('27419');
      cy.get(`[data-cy="accountId"]`).should('have.value', '27419');

      cy.get(`[data-cy="shopId"]`).type('15195');
      cy.get(`[data-cy="shopId"]`).should('have.value', '15195');

      cy.get(`[data-cy="user"]`).select(1);

      cy.get(entityCreateSaveButtonSelector).click();

      cy.wait('@postEntityRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(201);
        userInfo = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.location('pathname').should('eq', userInfoPageUrl);
    });
  });
});
