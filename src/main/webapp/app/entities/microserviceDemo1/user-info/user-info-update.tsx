import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getMyAccounts } from 'app/entities/microserviceDemo1/my-account/my-account.reducer';
import { getUsers } from 'app/shared/reducers/user-management';

import { createEntity, getEntity, reset, updateEntity } from './user-info.reducer';

export const UserInfoUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const users = useAppSelector(state => state.userManagement.users);
  const myAccounts = useAppSelector(state => state.microservicedemo1.myAccount.entities);
  const userInfoEntity = useAppSelector(state => state.microservicedemo1.userInfo.entity);
  const loading = useAppSelector(state => state.microservicedemo1.userInfo.loading);
  const updating = useAppSelector(state => state.microservicedemo1.userInfo.updating);
  const updateSuccess = useAppSelector(state => state.microservicedemo1.userInfo.updateSuccess);

  const handleClose = () => {
    navigate('/microservicedemo1/user-info');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getUsers({}));
    dispatch(getMyAccounts({}));
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.accountId !== undefined && typeof values.accountId !== 'number') {
      values.accountId = Number(values.accountId);
    }
    if (values.shopId !== undefined && typeof values.shopId !== 'number') {
      values.shopId = Number(values.shopId);
    }

    const entity = {
      ...userInfoEntity,
      ...values,
      user: users.find(it => it.id.toString() === values.user?.toString()),
      defaultAccount: myAccounts.find(it => it.id.toString() === values.defaultAccount?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {}
      : {
          ...userInfoEntity,
          user: userInfoEntity?.user?.id,
          defaultAccount: userInfoEntity?.defaultAccount?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="microserviceDemo1App.microserviceDemo1UserInfo.home.createOrEditLabel" data-cy="UserInfoCreateUpdateHeading">
            <Translate contentKey="microserviceDemo1App.microserviceDemo1UserInfo.home.createOrEditLabel">
              Create or edit a UserInfo
            </Translate>
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm mode="all" defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew && (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="user-info-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('microserviceDemo1App.microserviceDemo1UserInfo.accountId')}
                id="user-info-accountId"
                name="accountId"
                data-cy="accountId"
                type="text"
              />
              <ValidatedField
                label={translate('microserviceDemo1App.microserviceDemo1UserInfo.shopId')}
                id="user-info-shopId"
                name="shopId"
                data-cy="shopId"
                type="text"
              />
              <ValidatedField
                id="user-info-user"
                name="user"
                data-cy="user"
                label={translate('microserviceDemo1App.microserviceDemo1UserInfo.user')}
                type="select"
              >
                <option value="" key="0" />
                {users
                  ? users.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.login}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <ValidatedField
                id="user-info-defaultAccount"
                name="defaultAccount"
                data-cy="defaultAccount"
                label={translate('microserviceDemo1App.microserviceDemo1UserInfo.defaultAccount')}
                type="select"
              >
                <option value="" key="0" />
                {myAccounts
                  ? myAccounts.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button
                as={Link as any}
                id="cancel-save"
                data-cy="entityCreateCancelButton"
                to="/microservicedemo1/user-info"
                replace
                variant="info"
              >
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">
                  <Translate contentKey="entity.action.back">Back</Translate>
                </span>
              </Button>
              &nbsp;
              <Button variant="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp;
                <Translate contentKey="entity.action.save">Save</Translate>
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default UserInfoUpdate;
