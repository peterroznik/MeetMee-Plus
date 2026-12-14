import { ConnectorConfig, DataConnect, QueryRef, QueryPromise, ExecuteQueryOptions, MutationRef, MutationPromise } from 'firebase/data-connect';

export const connectorConfig: ConnectorConfig;

export type TimestampString = string;
export type UUIDString = string;
export type Int64String = string;
export type DateString = string;




export interface Attendee_Key {
  id: UUIDString;
  __typename?: 'Attendee_Key';
}

export interface CreateUserData {
  user_insert: User_Key;
}

export interface CreateUserVariables {
  displayName: string;
  email: string;
  bio?: string | null;
  profileImageUrl?: string | null;
  latitude?: number | null;
  longitude?: number | null;
}

export interface GetUsersData {
  users: ({
    id: UUIDString;
    displayName: string;
    email: string;
    bio?: string | null;
    profileImageUrl?: string | null;
    latitude?: number | null;
    longitude?: number | null;
  } & User_Key)[];
}

export interface Happening_Key {
  id: UUIDString;
  __typename?: 'Happening_Key';
}

export interface ListHappeningsData {
  happenings: ({
    id: UUIDString;
    title: string;
    startTime: TimestampString;
    endTime: TimestampString;
    latitude: number;
    longitude: number;
    description?: string | null;
    maxAttendees?: number | null;
  } & Happening_Key)[];
}

export interface LocationUpdate_Key {
  id: UUIDString;
  __typename?: 'LocationUpdate_Key';
}

export interface Message_Key {
  id: UUIDString;
  __typename?: 'Message_Key';
}

export interface User_Key {
  id: UUIDString;
  __typename?: 'User_Key';
}

interface GetUsersRef {
  /* Allow users to create refs without passing in DataConnect */
  (): QueryRef<GetUsersData, undefined>;
  /* Allow users to pass in custom DataConnect instances */
  (dc: DataConnect): QueryRef<GetUsersData, undefined>;
  operationName: string;
}
export const getUsersRef: GetUsersRef;

export function getUsers(options?: ExecuteQueryOptions): QueryPromise<GetUsersData, undefined>;
export function getUsers(dc: DataConnect, options?: ExecuteQueryOptions): QueryPromise<GetUsersData, undefined>;

interface ListHappeningsRef {
  /* Allow users to create refs without passing in DataConnect */
  (): QueryRef<ListHappeningsData, undefined>;
  /* Allow users to pass in custom DataConnect instances */
  (dc: DataConnect): QueryRef<ListHappeningsData, undefined>;
  operationName: string;
}
export const listHappeningsRef: ListHappeningsRef;

export function listHappenings(options?: ExecuteQueryOptions): QueryPromise<ListHappeningsData, undefined>;
export function listHappenings(dc: DataConnect, options?: ExecuteQueryOptions): QueryPromise<ListHappeningsData, undefined>;

interface CreateUserRef {
  /* Allow users to create refs without passing in DataConnect */
  (vars: CreateUserVariables): MutationRef<CreateUserData, CreateUserVariables>;
  /* Allow users to pass in custom DataConnect instances */
  (dc: DataConnect, vars: CreateUserVariables): MutationRef<CreateUserData, CreateUserVariables>;
  operationName: string;
}
export const createUserRef: CreateUserRef;

export function createUser(vars: CreateUserVariables): MutationPromise<CreateUserData, CreateUserVariables>;
export function createUser(dc: DataConnect, vars: CreateUserVariables): MutationPromise<CreateUserData, CreateUserVariables>;

