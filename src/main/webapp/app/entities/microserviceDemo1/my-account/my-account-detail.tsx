import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './my-account.reducer';

export const MyAccountDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const myAccountEntity = useAppSelector(state => state.microservicedemo1.myAccount.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="myAccountDetailsHeading">
          <Translate contentKey="microserviceDemo1App.microserviceDemo1MyAccount.detail.title">MyAccount</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{myAccountEntity.id}</dd>
          <dt>
            <span id="balance">
              <Translate contentKey="microserviceDemo1App.microserviceDemo1MyAccount.balance">Balance</Translate>
            </span>
          </dt>
          <dd>{myAccountEntity.balance}</dd>
          <dt>
            <span id="type">
              <Translate contentKey="microserviceDemo1App.microserviceDemo1MyAccount.type">Type</Translate>
            </span>
          </dt>
          <dd>{myAccountEntity.type}</dd>
        </dl>
        <Button as={Link as any} to="/microservicedemo1/my-account" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/microservicedemo1/my-account/${myAccountEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default MyAccountDetail;
