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

describe('MyAccount e2e test', () => {
  const myAccountPageUrl = '/microservicedemo1/my-account';
  let username: string;
  let password: string;
  const myAccountSample = {};

  let myAccount;

  before(() => {
    cy.credentials().then(credentials => {
      ({ username, password } = credentials);
    });
  });

  beforeEach(() => {
    cy.login(username, password);
  });

  beforeEach(() => {
    cy.intercept('GET', '/services/microservicedemo1/api/my-accounts+(?*|)').as('entitiesRequest');
    cy.intercept('POST', '/services/microservicedemo1/api/my-accounts').as('postEntityRequest');
    cy.intercept('DELETE', '/services/microservicedemo1/api/my-accounts/*').as('deleteEntityRequest');
  });

  afterEach(() => {
    if (myAccount) {
      cy.authenticatedRequest({
        method: 'DELETE',
        url: `/services/microservicedemo1/api/my-accounts/${myAccount.id}`,
      }).then(() => {
        myAccount = undefined;
      });
    }
  });

  it('MyAccounts menu should load MyAccounts page', () => {
    cy.visit('/');
    cy.clickOnEntityMenuItem('microservicedemo1/my-account');
    cy.wait('@entitiesRequest').then(({ response }) => {
      if (response?.body.length === 0) {
        cy.get(entityTableSelector).should('not.exist');
      } else {
        cy.get(entityTableSelector).should('exist');
      }
    });
    cy.getEntityHeading('MyAccount').should('exist');
    cy.location('pathname').should('eq', myAccountPageUrl);
  });

  describe('MyAccount page', () => {
    it('should have translated page title', () => {
      cy.visit(myAccountPageUrl);
      cy.getEntityHeading('MyAccount').should('not.contain', 'microserviceDemo1App.microserviceDemo1MyAccount.home.title');
    });

    describe('create button click', () => {
      beforeEach(() => {
        cy.visit(myAccountPageUrl);
        cy.wait('@entitiesRequest');
      });

      it('should load create MyAccount page', () => {
        cy.get(entityCreateButtonSelector).click();
        cy.location('pathname').should('eq', `${myAccountPageUrl}/new`);
        cy.getEntityCreateUpdateHeading('MyAccount');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', myAccountPageUrl);
      });
    });

    describe('with existing value', () => {
      beforeEach(() => {
        cy.authenticatedRequest({
          method: 'POST',
          url: '/services/microservicedemo1/api/my-accounts',
          body: myAccountSample,
        }).then(({ body }) => {
          myAccount = body;

          cy.intercept(
            {
              method: 'GET',
              url: '/services/microservicedemo1/api/my-accounts+(?*|)',
              times: 1,
            },
            {
              statusCode: 200,
              headers: {
                link: '<http://localhost/services/microservicedemo1/api/my-accounts?page=0&size=20>; rel="last",<http://localhost/services/microservicedemo1/api/my-accounts?page=0&size=20>; rel="first"',
              },
              body: [myAccount],
            },
          ).as('entitiesRequestInternal');
        });

        cy.visit(myAccountPageUrl);

        cy.wait('@entitiesRequestInternal');
      });

      it('detail button click should load details MyAccount page', () => {
        cy.get(entityDetailsButtonSelector).first().click();
        cy.getEntityDetailsHeading('myAccount');
        cy.get(entityDetailsBackButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', myAccountPageUrl);
      });

      it('edit button click should load edit MyAccount page and go back', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('MyAccount');
        cy.get(entityCreateSaveButtonSelector).should('exist');
        cy.get(entityCreateCancelButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', myAccountPageUrl);
      });

      it('edit button click should load edit MyAccount page and save', () => {
        cy.get(entityEditButtonSelector).first().click();
        cy.getEntityCreateUpdateHeading('MyAccount');
        cy.get(entityCreateSaveButtonSelector).click();
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', myAccountPageUrl);
      });

      it('last delete button click should delete instance of MyAccount', () => {
        cy.intercept('GET', '/services/microservicedemo1/api/my-accounts/*').as('dialogDeleteRequest');
        cy.get(entityDeleteButtonSelector).last().click();
        cy.wait('@dialogDeleteRequest');
        cy.getEntityDeleteDialogHeading('myAccount').should('exist');
        cy.get(entityConfirmDeleteButtonSelector).click();
        cy.wait('@deleteEntityRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(204);
        });
        cy.wait('@entitiesRequest').then(({ response }) => {
          expect(response?.statusCode).to.equal(200);
        });
        cy.location('pathname').should('eq', myAccountPageUrl);

        myAccount = undefined;
      });
    });
  });

  describe('new MyAccount page', () => {
    beforeEach(() => {
      cy.visit(myAccountPageUrl);
      cy.get(entityCreateButtonSelector).click();
      cy.getEntityCreateUpdateHeading('MyAccount');
    });

    it('should create an instance of MyAccount', () => {
      cy.get(`[data-cy="balance"]`).type('2465.2');
      cy.get(`[data-cy="balance"]`).should('have.value', '2465.2');

      cy.get(`[data-cy="type"]`).select('COMPANY');

      cy.get(entityCreateSaveButtonSelector).click();

      cy.wait('@postEntityRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(201);
        myAccount = response.body;
      });
      cy.wait('@entitiesRequest').then(({ response }) => {
        expect(response?.statusCode).to.equal(200);
      });
      cy.location('pathname').should('eq', myAccountPageUrl);
    });
  });
});
