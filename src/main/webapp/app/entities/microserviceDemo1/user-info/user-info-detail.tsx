import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './user-info.reducer';

export const UserInfoDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const userInfoEntity = useAppSelector(state => state.microservicedemo1.userInfo.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="userInfoDetailsHeading">
          <Translate contentKey="microserviceDemo1App.microserviceDemo1UserInfo.detail.title">UserInfo</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{userInfoEntity.id}</dd>
          <dt>
            <span id="accountId">
              <Translate contentKey="microserviceDemo1App.microserviceDemo1UserInfo.accountId">Account Id</Translate>
            </span>
          </dt>
          <dd>{userInfoEntity.accountId}</dd>
          <dt>
            <span id="shopId">
              <Translate contentKey="microserviceDemo1App.microserviceDemo1UserInfo.shopId">Shop Id</Translate>
            </span>
          </dt>
          <dd>{userInfoEntity.shopId}</dd>
          <dt>
            <Translate contentKey="microserviceDemo1App.microserviceDemo1UserInfo.user">User</Translate>
          </dt>
          <dd>{userInfoEntity.user ? userInfoEntity.user.login : ''}</dd>
          <dt>
            <Translate contentKey="microserviceDemo1App.microserviceDemo1UserInfo.defaultAccount">Default Account</Translate>
          </dt>
          <dd>{userInfoEntity.defaultAccount ? userInfoEntity.defaultAccount.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/microservicedemo1/user-info" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/microservicedemo1/user-info/${userInfoEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default UserInfoDetail;
