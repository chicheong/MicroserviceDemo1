import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import MyAccount from './my-account';
import MyAccountDeleteDialog from './my-account-delete-dialog';
import MyAccountDetail from './my-account-detail';
import MyAccountUpdate from './my-account-update';

const MyAccountRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<MyAccount />} />
    <Route path="new" element={<MyAccountUpdate />} />
    <Route path=":id">
      <Route index element={<MyAccountDetail />} />
      <Route path="edit" element={<MyAccountUpdate />} />
      <Route path="delete" element={<MyAccountDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default MyAccountRoutes;
